package egovframework.com.cmm.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;

import egovframework.com.cmm.util.EgovXssProtectionHeaderPostProcessor;

/**
 * X-XSS-Protection 은 0 으로 기록한다. (5.1.0 / Spring Security 6 기본값, OWASP 권고)
 */
class EgovXssProtectionHeaderTest {

	@Test
	@DisplayName("EgovSecurityHeaderFilter 는 xssProtection=true 일 때 X-XSS-Protection: 0 을 기록한다")
	void securityHeaderFilter() throws Exception {
		MockFilterConfig config = new MockFilterConfig();
		config.addInitParameter("sniff", "true");
		config.addInitParameter("xframeOptions", "SAMEORIGIN");
		config.addInitParameter("xssProtection", "true");
		EgovSecurityHeaderFilter filter = new EgovSecurityHeaderFilter();
		filter.init(config);

		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(new MockHttpServletRequest("GET", "/cmm/main/mainPage.do"), response, new MockFilterChain());

		assertEquals("0", response.getHeader("X-XSS-Protection"));
		assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
		assertEquals("SAMEORIGIN", response.getHeader("X-Frame-Options"));
	}

	@Test
	@DisplayName("Spring Security 헤더 writer 의 1; mode=block 을 0 으로 바꾼다")
	void springSecurityHeaderWriter() {
		XXssProtectionHeaderWriter writer = new XXssProtectionHeaderWriter();
		writer.setBlock(true); // egov-security:config xssProtection="true" 가 생성하는 설정

		Object processed = new EgovXssProtectionHeaderPostProcessor().postProcessAfterInitialization(writer, "writer");

		MockHttpServletResponse response = new MockHttpServletResponse();
		((XXssProtectionHeaderWriter) processed).writeHeaders(new MockHttpServletRequest(), response);
		assertEquals("0", response.getHeader("X-XSS-Protection"));
	}

}
