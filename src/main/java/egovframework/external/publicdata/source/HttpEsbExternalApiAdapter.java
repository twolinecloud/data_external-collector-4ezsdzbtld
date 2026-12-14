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
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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

    /** 가이드 8.1: ESB가 본문 없이 보내는 코드. 본문이 있으면 기관 응답이다. */
    private static final Set<Integer> ESB_STATUSES = Set.of(400, 404, 502, 504);
    private static final int PREVIEW_LENGTH = 200;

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
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                // ESB는 기관의 3xx를 그대로 전달 - 따라가면 ESB를 우회해 기관에 직접 접속
                connection.setInstanceFollowRedirects(false);
            }
        };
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
        try {
            ResponseEntity<T> response = restTemplate.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), type);
            if (response.getStatusCode().is3xxRedirection()) {
                logger.warn("[ESB] 실패 source=외부기관 status={} ifId={} requestId={} 리다이렉트 응답(원주소 등록 확인)",
                    response.getStatusCode().value(), ifId, requestId);
                throw new RestClientException("ESB 리다이렉트 응답 status=" + response.getStatusCode().value() + " ifId=" + ifId);
            }
            return response.getBody();
        } catch (RestClientResponseException e) {
            logErrorResponse(e, call, ifId, requestId);
            throw e;
        }
    }

    private static void logErrorResponse(RestClientResponseException e, ExternalApiCall call, String ifId, String requestId) {
        int status = e.getStatusCode().value();
        String body = e.getResponseBodyAsString(StandardCharsets.UTF_8);
        // 기관도 빈 오류를 줄 수 있어(법제처 빈 404 전례) 본문 유무를 함께 남김
        logger.warn("[ESB] 실패 source={} status={} ifId={} requestId={} preview={}", sourceOf(status, body),
            status, ifId, requestId, body.isBlank() ? "(본문 없음)" : preview(body, call.key()));
    }

    static String sourceOf(int status, String body) {
        return body.isBlank() && ESB_STATUSES.contains(status) ? "ESB" : "외부기관";
    }

    static String preview(String body, String key) {
        String masked = key == null || key.isBlank() ? body
            : body.replace(key, "***").replace(URLDecoder.decode(key.replace("+", "%2B"), StandardCharsets.UTF_8), "***");
        String oneLine = masked.replaceAll("\\s+", " ").strip();
        return oneLine.length() > PREVIEW_LENGTH ? oneLine.substring(0, PREVIEW_LENGTH) + "..." : oneLine;
    }
}
