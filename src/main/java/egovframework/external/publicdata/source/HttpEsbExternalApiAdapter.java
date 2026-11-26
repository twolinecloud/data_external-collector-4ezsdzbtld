package egovframework.external.publicdata.source;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * ESB 경유 {@link ExternalApiPort} 구현(수행가이드 v2.0 5장): {@code {base-url}/external/{IF_ID}?{기관 쿼리}}.
 * 쿼리(인증키 포함)는 직접 연결과 똑같이 만들고 앞 주소만 바꾼다. ESB는 키를 넣지 않는다.
 *
 * <p>{@code public-data.esb.base-url}이 설정됐을 때만 빈이 생긴다. 없으면 {@code esb} 모드는 기동 시 실패한다.
 * IF_ID는 {@code public-data.esb.if-id.<operation>}에 operation마다 적는다.</p>
 */
@Component
@ConditionalOnProperty("public-data.esb.base-url")
public class HttpEsbExternalApiAdapter implements EsbExternalApiPort {

    private static final Logger logger = LogManager.getLogger(HttpEsbExternalApiAdapter.class);

    static final String BASE_URL = "public-data.esb.base-url";
    static final String IF_ID_PREFIX = "public-data.esb.if-id";

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final Map<String, String> ifIdByOperation;

    @Autowired
    public HttpEsbExternalApiAdapter(Environment environment) {
        this(defaultRestTemplate(), environment.getProperty(BASE_URL),
            Binder.get(environment).bind(IF_ID_PREFIX, Bindable.mapOf(String.class, String.class)).orElse(Map.of()));
    }

    HttpEsbExternalApiAdapter(RestTemplate restTemplate, String baseUrl, Map<String, String> ifIdByOperation) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException(BASE_URL + " 값이 비어 있습니다");
        }
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl.strip().replaceAll("/+$", "");
        this.ifIdByOperation = Map.copyOf(ifIdByOperation);
    }

    /** 가이드 5.5: 연결 10초, 읽기 45초 이상(ESB 전체 40초보다 길게). */
    private static RestTemplate defaultRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(45).toMillis());
        RestTemplate restTemplate = new RestTemplate(factory);
        // charset 없는 응답의 한글이 깨지지 않게 문자열은 UTF-8로 읽는다.
        restTemplate.getMessageConverters().replaceAll(c -> c instanceof StringHttpMessageConverter
            ? new StringHttpMessageConverter(StandardCharsets.UTF_8) : c);
        return restTemplate;
    }

    @Override
    public String getText(ExternalApiCall call) {
        return get(call, String.class);
    }

    @Override
    public byte[] getBytes(ExternalApiCall call) {
        return get(call, byte[].class);
    }

    private <T> T get(ExternalApiCall call, Class<T> type) {
        String ifId = ifIdByOperation.get(call.operation().toLowerCase(Locale.ROOT));
        if (ifId == null || ifId.isBlank()) {
            throw new IllegalArgumentException(IF_ID_PREFIX + "." + call.operation() + " 이 설정되지 않았습니다");
        }
        URI uri = DirectExternalApiAdapter.uriOf(baseUrl + "/external/" + ifId.strip(), call);
        String requestId = UUID.randomUUID().toString();
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Request-ID", requestId);
        // 쿼리에는 인증키가 있어 남기지 않는다. 장애 문의에는 IF_ID와 X-Request-ID가 필요하다.
        logger.info("[ESB] 호출 operation={} ifId={} requestId={}", call.operation(), ifId, requestId);
        return restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), type).getBody();
    }
}
