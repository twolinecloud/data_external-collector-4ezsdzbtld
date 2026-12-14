package egovframework.external.publicdata.transfer;

import egovframework.external.publicdata.source.DirectExternalApiAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MolegLawMstLookupTest {

    private static final String TWO = """
        {"LawSearch": {"law": [
          {"법령ID": "001702", "법령일련번호": "111", "시행일자": "20250101", "현행연혁코드": "현행"},
          {"법령ID": "001702", "법령일련번호": "222", "시행일자": "20260910", "현행연혁코드": "현행"},
          {"법령ID": "009999", "법령일련번호": "333", "시행일자": "20260910", "현행연혁코드": "현행"}]}}
        """;

    @Test
    void 법령ID가_같고_시행일자도_같은_항목의_MST를_고른다() throws Exception {
        assertThat(MolegLawMstLookup.pick(TWO, "001702", "20260910", true)).isEqualTo("222");
    }

    @Test
    void 시행일자가_맞는_항목이_없으면_법령ID가_같은_첫_항목() throws Exception {
        assertThat(MolegLawMstLookup.pick(TWO, "001702", "20000101", true)).isEqualTo("111");
    }

    @Test
    void 시행예정_검색처럼_폴백을_끄면_시행일자가_정확히_같은_항목만_고른다() throws Exception {
        assertThat(MolegLawMstLookup.pick(TWO, "001702", "20260910", false)).isEqualTo("222");
        assertThat(MolegLawMstLookup.pick(TWO, "001702", "20000101", false)).isNull();
    }

    @Test
    void 법령ID가_다른_항목은_고르지_않는다() throws Exception {
        assertThat(MolegLawMstLookup.pick(TWO, "777777", "20260910", true)).isNull();
    }

    @Test
    void 결과가_하나뿐이라_객체로_와도_읽고_없으면_null() throws Exception {
        String one = "{\"LawSearch\": {\"law\": {\"법령ID\": \"1\", \"법령일련번호\": \"55\", \"시행일자\": \"20260101\"}}}";
        assertThat(MolegLawMstLookup.pick(one, "1", "20260101", true)).isEqualTo("55");
        assertThat(MolegLawMstLookup.pick("{\"LawSearch\": {\"totalCnt\": \"0\"}}", "1", "20260101", true)).isNull();
    }

    @Test
    void 검색_요청은_lawSearch로_보내고_한글_법령명을_한_번만_인코딩한다() throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("https://www.law.go.kr/DRF/lawSearch.do?OC=test&target=eflaw&type=JSON&nw=3"
            + "&display=100&query=%ED%98%95%EB%B2%95")).andRespond(withSuccess(TWO, MediaType.APPLICATION_JSON));

        assertThat(lookup(restTemplate).find(doc())).isEqualTo("222");
        server.verify();
    }

    @Test
    void 호출_실패는_다시_시도할_수_있는_실패다() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer.createServer(restTemplate).expect(anything()).andRespond(withServerError());

        assertThatThrownBy(() -> lookup(restTemplate).find(doc())).isInstanceOf(LawMstLookup.LookupException.class);
    }

    private static MolegLawMstLookup lookup(RestTemplate restTemplate) {
        return new MolegLawMstLookup(new DirectExternalApiAdapter(restTemplate),
            "https://www.law.go.kr/DRF/lawService.do", "test");
    }

    private static LawDocument doc() {
        return new LawDocument(LawDocument.LAW, "001702", "형법", "법률", "20260901", "20260910", "법무부",
            "{}", List.of(), List.of());
    }

    @Test
    void JSON이_아닌_응답은_다시_시도할_수_있는_실패다() {
        assertThatThrownBy(() -> MolegLawMstLookup.pick("<html>error</html>", "1", "", true))
            .isInstanceOf(LawMstLookup.LookupException.class);
    }
}
