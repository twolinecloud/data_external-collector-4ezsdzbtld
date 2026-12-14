package egovframework.external.publicdata.source;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** application.yml 의 IF_ID 매핑이 수집기가 실제로 호출하는 주소와 맞는지 확인한다(ESB 수행가이드 v2.0 5.3). */
class EsbIfIdMappingTest {

    private static StandardEnvironment environment(Map<String, Object> envVars) throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        MutablePropertySources sources = environment.getPropertySources();
        sources.remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        sources.replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, new SystemEnvironmentPropertySource(
            StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, envVars));
        new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yml"))
            .forEach(sources::addLast);
        return environment;
    }

    private static Map<String, String> bind(StandardEnvironment environment, String prefix) {
        return Binder.get(environment).bind(prefix, Bindable.mapOf(String.class, String.class)).orElse(Map.of());
    }

    @ParameterizedTest
    @CsvSource({
        "public-data.kma.village-forecast.endpoint, /getVilageFcst, IF_PDP_001",
        "public-data.kma.village-forecast.endpoint, /getUltraSrtNcst, IF_PDP_006",
        "public-data.kma.village-forecast.endpoint, /getUltraSrtFcst, IF_PDP_007",
        "public-data.kma.weather-warning.endpoint, /getWthrWrnList, IF_PDP_002",
        "public-data.kma.weather-warning.endpoint, /getWthrWrnMsg, IF_PDP_008",
        "public-data.kma.living-wthr-idx.endpoint, /getUVIdxV5, IF_PDP_003",
        "public-data.kma.living-wthr-idx.endpoint, /getAirDiffusionIdxV5, IF_PDP_009",
        "public-data.airkorea.endpoint, /getCtprvnRltmMesureDnsty, IF_PDP_005",
        "public-data.airkorea.endpoint, /getMinuDustFrcstDspth, IF_PDP_010",
        "public-data.kma.asos-hourly.endpoint, '', IF_KMA_001",
        "public-data.kma.warning-zone.endpoint, '', IF_KMA_002",
        "public-data.safetydata.endpoint, '', IF_MOI_001",
        "public-data.moleg.endpoint, '', IF_MGL_002",
    })
    void 실제_호출_주소의_operation이_IF_ID로_연결된다(String endpointKey, String path, String ifId) throws IOException {
        StandardEnvironment environment = environment(Map.of());
        ExternalApiCall call = new ExternalApiCall(ExternalApiCall.Channel.DEFAULT, "s", "a",
            environment.getRequiredProperty(endpointKey) + path, "serviceKey", "k", Map.of(), false);

        assertEquals(ifId, bind(environment, HttpEsbExternalApiAdapter.IF_ID_PREFIX).get(call.operation()));
    }

    @ParameterizedTest
    @CsvSource({
        "https://www.law.go.kr/DRF/lawSearch.do, IF_MGL_001",
        "https://api.opentopodata.org/v1/srtm30m, IF_OTD_001",
    })
    void yml에_주소가_없는_API도_IF_ID로_연결된다(String endpoint, String ifId) throws IOException {
        ExternalApiCall call = new ExternalApiCall(ExternalApiCall.Channel.SHORT, "s", "a", endpoint, null, null, Map.of(), false);

        assertEquals(ifId, bind(environment(Map.of()), HttpEsbExternalApiAdapter.IF_ID_PREFIX).get(call.operation()));
    }

    @Test
    void 기본_설정은_base_url과_모드가_없어_직접_연결을_유지한다() throws IOException {
        StandardEnvironment environment = environment(Map.of());

        assertNull(environment.getProperty(HttpEsbExternalApiAdapter.BASE_URL));
        assertEquals(Map.of(), bind(environment, RoutingExternalApiPort.PREFIX));
    }

    @Test
    void 환경변수로_base_url과_모드를_주입할_수_있다() throws IOException {
        StandardEnvironment environment = environment(Map.of(
            "PUBLIC_DATA_ESB_BASE_URL", "http://esb:8233",
            // 맵 바인딩은 PUBLIC_DATA_ 형식을 인식하지 않음
            "PUBLICDATA_SOURCE_MODE_GETVILAGEFCST", "esb"));

        assertEquals("http://esb:8233", environment.getProperty(HttpEsbExternalApiAdapter.BASE_URL));
        assertEquals(Map.of("getvilagefcst", "esb"), bind(environment, RoutingExternalApiPort.PREFIX));
    }
}
