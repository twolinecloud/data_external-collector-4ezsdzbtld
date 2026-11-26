package egovframework.external.publicdata.source;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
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
