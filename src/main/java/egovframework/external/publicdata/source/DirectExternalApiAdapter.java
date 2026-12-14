package egovframework.external.publicdata.source;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.StringJoiner;

/**
 * 원천 API에 직접 연결하는 {@link ExternalApiPort} 구현. 각 클라이언트가 예전에 직접 하던 URL 조립과
 * {@code RestTemplate.getForObject(URI, ...)} 호출을 그대로 옮겼다 - 동작이 바뀌면 안 된다.
 *
 * <p>인증 키는 이미 URL-encode된 문자열이라 {@code URI.create}로 직접 만든다. String 오버로드를 쓰면
 * URI 템플릿으로 취급해 키를 한 번 더 인코딩해 깨뜨린다(공공데이터포털 연동의 흔한 실수).</p>
 */
@Component
public class DirectExternalApiAdapter implements ExternalApiPort {

    private final RestTemplate defaultRestTemplate;
    private final RestTemplate apiHubRestTemplate;
    private final RestTemplate shortRestTemplate;

    @Autowired
    public DirectExternalApiAdapter(@Qualifier("restTemplate") RestTemplate defaultRestTemplate,
                                    @Qualifier("kmaApiHubRestTemplate") RestTemplate apiHubRestTemplate) {
        this(defaultRestTemplate, apiHubRestTemplate, shortRestTemplate());
    }

    private DirectExternalApiAdapter(RestTemplate defaultRestTemplate, RestTemplate apiHubRestTemplate,
                                     RestTemplate shortRestTemplate) {
        this.defaultRestTemplate = defaultRestTemplate;
        this.apiHubRestTemplate = apiHubRestTemplate;
        this.shortRestTemplate = shortRestTemplate;
    }

    /** 하나의 RestTemplate으로 모든 채널을 처리하는 구성 - 테스트와 단일 설정용. */
    public DirectExternalApiAdapter(RestTemplate restTemplate) {
        this(restTemplate, restTemplate, restTemplate);
    }

    private static RestTemplate shortRestTemplate() {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build());
        factory.setReadTimeout(Duration.ofSeconds(30));
        RestTemplate restTemplate = new RestTemplate(factory);
        restTemplate.getMessageConverters().replaceAll(c -> c instanceof StringHttpMessageConverter
            ? new StringHttpMessageConverter(StandardCharsets.UTF_8) : c);
        return restTemplate;
    }

    @Override
    public String getText(ExternalApiCall call) {
        return restTemplateOf(call).getForObject(uriOf(call), String.class);
    }

    @Override
    public byte[] getBytes(ExternalApiCall call) {
        return restTemplateOf(call).getForObject(uriOf(call), byte[].class);
    }

    private RestTemplate restTemplateOf(ExternalApiCall call) {
        return switch (call.channel()) {
            case DEFAULT -> defaultRestTemplate;
            case API_HUB -> apiHubRestTemplate;
            case SHORT -> shortRestTemplate;
        };
    }

    /** @throws IllegalArgumentException URI 형식이 잘못된 경우(호출하는 쪽이 요청 오류로 분류) */
    static URI uriOf(ExternalApiCall call) {
        return uriOf(call.endpoint(), call);
    }

    /** 쿼리 조립은 그대로 두고 앞 주소만 {@code baseUrl}로 바꾼다 - ESB 경유가 같은 쿼리를 보내기 위한 것. */
    static URI uriOf(String baseUrl, ExternalApiCall call) {
        StringJoiner query = new StringJoiner("&", baseUrl + "?", "");
        if (call.keyParam() != null) {
            query.add(call.keyParam() + "=" + call.key());
        }
        call.params().forEach((name, value) ->
            query.add(name + "=" + (call.encodeParams() ? URLEncoder.encode(value, StandardCharsets.UTF_8) : value)));
        return URI.create(query.toString());
    }
}
