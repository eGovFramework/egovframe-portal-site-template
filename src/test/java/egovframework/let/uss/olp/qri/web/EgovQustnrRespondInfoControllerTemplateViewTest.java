package egovframework.let.uss.olp.qri.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * 설문템플릿 뷰 이름(templateUrl) 검증 단위 테스트
 */
@DisplayName("설문템플릿 뷰 이름 검증")
class EgovQustnrRespondInfoControllerTemplateViewTest {

	@ParameterizedTest
	@DisplayName("설문템플릿 뷰 네임스페이스 내부의 뷰 이름은 허용한다")
	@ValueSource(strings = {
			"/uss/olp/qri/template/template",
			"/uss/olp/mgt/template/template",
			"/uss/olp/qri/template/custom_01/template-a" })
	void allowsTemplateViews(String viewName) {
		assertTrue(EgovQustnrRespondInfoController.isSafeTemplateView(viewName));
	}

	@ParameterizedTest
	@DisplayName("경로 조작·뷰 접두사·접미사 무력화 값은 거부한다")
	@NullAndEmptySource
	@ValueSource(strings = {
			"/uss/olp/qri/template/../../../../../classes/egovframework/egovProps/globals.properties?",
			"/uss/olp/qri/template/%2e%2e/%2e%2e/%2e%2e/%2e%2e/%2e%2e/classes/egovframework/egovProps/globals.properties?",
			"/uss/olp/qri/template/%2E%2E/%2E%2E/%2E%2E/web.xml?",
			"/uss/olp/qri/template/%252e%252e/web.xml",
			"/uss/olp/qri/template/template?",
			"/uss/olp/qri/template/template#",
			"/uss/olp/qri/template/template;x",
			"/uss/olp/qri/template/..\\..\\web.xml",
			"/uss/olp/qri/template/template.jsp",
			"/uss/olp/qri/template/",
			"/uss/olp/qri/template//template",
			"/uss/olp/qri/template/template\n",
			" /uss/olp/qri/template/template",
			"forward:/uss/olp/qri/template/template",
			"redirect:http://example.com/",
			"/uss/olp/qnn/EgovQustnrRespondInfoManageList",
			"/WEB-INF/web.xml" })
	void rejectsUnsafeViews(String viewName) {
		assertFalse(EgovQustnrRespondInfoController.isSafeTemplateView(viewName));
	}
}
