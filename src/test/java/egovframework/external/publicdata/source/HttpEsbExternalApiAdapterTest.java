package egovframework.external.publicdata.source;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpEsbExternalApiAdapterTest {

    private static ExternalApiCall call(String operationPath) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("base_date", "20261126");
        params.put("nx", "60");
        return new ExternalApiCall(ExternalApiCall.Channel.DEFAULT, "s", "a",
            "https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/" + operationPath,
            "serviceKey", "abc%2Bdef%3D%3D", params, false);
    }

    @Test
    void 앞_주소만_바꾸고_쿼리와_인코딩된_키는_그대로_보낸다() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("http://esb:8233/external/IF_PDP_001?serviceKey=abc%2Bdef%3D%3D&base_date=20261126&nx=60"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header("X-Request-ID", org.hamcrest.Matchers.matchesPattern("[A-Za-z0-9_-]{1,128}")))
            .andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));

        HttpEsbExternalApiAdapter adapter = new HttpEsbExternalApiAdapter(restTemplate, "http://esb:8233/",
            Map.of("getvilagefcst", "IF_PDP_001"));

        assertEquals("ok", adapter.getText(call("getVilageFcst")));
        server.verify();
    }

    @Test
    void IF_ID가_없는_operation은_보내지_않고_실패한다() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        HttpEsbExternalApiAdapter adapter = new HttpEsbExternalApiAdapter(restTemplate, "http://esb:8233", Map.of());

        assertThrows(IllegalArgumentException.class, () -> adapter.getText(call("getUltraSrtNcst")));
        server.verify();
    }

    @Test
    void 오류_응답은_예외_계열을_유지한다() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(method(HttpMethod.GET)).andRespond(withStatus(HttpStatus.NOT_FOUND));
        server.expect(method(HttpMethod.GET)).andRespond(withStatus(HttpStatus.BAD_GATEWAY).body("<html>기관 오류</html>"));
        HttpEsbExternalApiAdapter adapter = new HttpEsbExternalApiAdapter(restTemplate, "http://esb:8233",
            Map.of("getvilagefcst", "IF_PDP_001"));

        assertThrows(HttpClientErrorException.class, () -> adapter.getText(call("getVilageFcst")));
        assertThrows(HttpServerErrorException.class, () -> adapter.getText(call("getVilageFcst")));
    }

    @Test
    void 리다이렉트를_따라가지_않고_실패로_처리한다() throws Exception {
        AtomicInteger followed = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        server.createContext("/external/IF_PDP_001", ex -> {
            ex.getResponseHeaders().add("Location", base + "/agency");
            ex.sendResponseHeaders(302, -1);
            ex.close();
        });
        server.createContext("/agency", ex -> {
            followed.incrementAndGet();
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        server.start();
        try {
            StandardEnvironment environment = new StandardEnvironment();
            environment.getPropertySources().addFirst(new MapPropertySource("t", Map.of(
                "public-data.esb.base-url", base, "public-data.esb.if-id.getvilagefcst", "IF_PDP_001")));
            HttpEsbExternalApiAdapter adapter = new HttpEsbExternalApiAdapter(environment);

            assertThrows(RestClientException.class, () -> adapter.getText(call("getVilageFcst")));
            assertEquals(0, followed.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void 본문_없는_ESB_코드만_ESB_오류로_구분한다() {
        for (int status : new int[] {400, 404, 502, 504}) {
            assertEquals("ESB", HttpEsbExternalApiAdapter.sourceOf(status, ""));
            assertEquals("외부기관", HttpEsbExternalApiAdapter.sourceOf(status, "<html/>"));
        }
        assertEquals("외부기관", HttpEsbExternalApiAdapter.sourceOf(500, ""));
    }

    @Test
    void 미리보기는_인증키를_가리고_길이를_제한한다() {
        assertEquals("key=*** raw=***", HttpEsbExternalApiAdapter.preview("key=abc%2Bdef\n raw=abc+def", "abc%2Bdef"));
        assertEquals(203, HttpEsbExternalApiAdapter.preview("x".repeat(500), null).length());
    }

    @Test
    void base_url이_있을_때만_빈이_생긴다() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            ctx.register(HttpEsbExternalApiAdapter.class);
            ctx.refresh();
            assertEquals(0, ctx.getBeanNamesForType(EsbExternalApiPort.class).length);
        }
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            ctx.getEnvironment().getPropertySources().addFirst(new MapPropertySource("t",
                Map.of("public-data.esb.base-url", "http://esb:8233")));
            ctx.register(HttpEsbExternalApiAdapter.class);
            ctx.refresh();
            assertEquals(1, ctx.getBeanNamesForType(EsbExternalApiPort.class).length);
        }
    }
}
