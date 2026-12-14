package egovframework.external.publicdata.collector;

import egovframework.external.publicdata.source.DirectExternalApiAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenTopoDataElevationLookupTest {

    private static final String ENDPOINT = "https://topo.example.invalid/v1/srtm30m";
    private static final String URL = ENDPOINT + "?locations=33.500000,126.500000";

    private final RestTemplate restTemplate = new RestTemplate();
    private final MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
    private final OpenTopoDataElevationLookup lookup =
        new OpenTopoDataElevationLookup(new DirectExternalApiAdapter(restTemplate), ENDPOINT, true);

    @Test
    void 키_파라미터_없이_호출하고_결과를_보관한다() {
        server.expect(requestTo(URL))
            .andRespond(withSuccess("{\"results\":[{\"elevation\":210.0}]}", MediaType.APPLICATION_JSON));

        assertThat(lookup.elevationM(33.5, 126.5)).contains(210.0);
        assertThat(lookup.elevationM(33.5, 126.5)).contains(210.0);
        server.verify();
    }

    @Test
    void 실패하면_빈_값을_주고_바로_다시_묻지_않는다() {
        server.expect(requestTo(URL)).andRespond(withServerError());

        assertThat(lookup.elevationM(33.5, 126.5)).isEmpty();
        assertThat(lookup.elevationM(33.5, 126.5)).isEmpty();
        server.verify();
    }
}
