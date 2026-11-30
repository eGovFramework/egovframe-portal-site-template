package egovframework.com.cmm.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;

import org.apache.commons.fileupload.FileCountLimitExceededException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/**
 * 요청당 파트 수는 파싱 단계(commons-fileupload fileCountMax)에서 제한한다.
 */
class EgovMultipartResolverPartCountTest {

	private static final String BOUNDARY = "----EgovBoundary";

	private static MockHttpServletRequest multipartRequest(int fieldCount, String encoding) {
		StringBuilder body = new StringBuilder();
		for (int i = 0; i < fieldCount; i++) {
			body.append("--").append(BOUNDARY).append("\r\n")
				.append("Content-Disposition: form-data; name=\"f").append(i).append("\"\r\n\r\n")
				.append("v").append(i).append("\r\n");
		}
		body.append("--").append(BOUNDARY).append("--\r\n");

		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/cop/bbs/insertBoardArticle.do");
		request.setContentType("multipart/form-data; boundary=" + BOUNDARY);
		request.setCharacterEncoding(encoding);
		request.setContent(body.toString().getBytes(StandardCharsets.UTF_8));
		return request;
	}

	private static EgovMultipartResolver resolver(long maxPartCount) {
		EgovMultipartResolver resolver = new EgovMultipartResolver();
		resolver.setDefaultEncoding("UTF-8");
		resolver.setMaxPartCount(maxPartCount);
		return resolver;
	}

	@Test
	@DisplayName("제한 이내의 파트 수는 정상 파싱한다")
	void withinLimit() {
		MultipartHttpServletRequest result = resolver(3).resolveMultipart(multipartRequest(3, "UTF-8"));
		assertEquals("v2", result.getParameter("f2"));
	}

	@Test
	@DisplayName("제한을 넘는 파트 수는 파싱 중에 거부한다")
	void overLimit() {
		MultipartException e = assertThrows(MultipartException.class,
				() -> resolver(3).resolveMultipart(multipartRequest(4, "UTF-8")));
		assertInstanceOf(FileCountLimitExceededException.class, e.getCause());
	}

	@Test
	@DisplayName("요청 인코딩이 기본값과 달라 FileUpload 를 새로 만들어도 제한을 적용한다")
	void overLimitWithDifferentEncoding() {
		MultipartException e = assertThrows(MultipartException.class,
				() -> resolver(3).resolveMultipart(multipartRequest(4, "EUC-KR")));
		assertInstanceOf(FileCountLimitExceededException.class, e.getCause());
	}

	@Test
	@DisplayName("설정하지 않거나 0 이하이면 기본값(50)을 쓴다")
	void defaultLimit() {
		EgovMultipartResolver resolver = new EgovMultipartResolver();
		assertEquals(EgovMultipartResolver.DEFAULT_MAX_PART_COUNT, resolver.getFileUpload().getFileCountMax());
		resolver.setMaxPartCount(0);
		assertEquals(EgovMultipartResolver.DEFAULT_MAX_PART_COUNT, resolver.getFileUpload().getFileCountMax());
		assertThrows(MultipartException.class, () -> {
			EgovMultipartResolver r = new EgovMultipartResolver();
			r.setDefaultEncoding("UTF-8");
			r.resolveMultipart(multipartRequest(51, "UTF-8"));
		});
	}

}
