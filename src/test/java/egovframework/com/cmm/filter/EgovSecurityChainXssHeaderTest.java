package egovframework.com.cmm.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.annotation.Resource;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.FilterChainProxy;

import egovframework.test.EgovTestAbstractSpringMvc;

/**
 * egov-security:config(xssProtection="true") 가 만든 실제 Spring Security 필터 체인도 X-XSS-Protection: 0 을 기록한다.
 * (context-security.xml 의 EgovXssProtectionHeaderPostProcessor 적용 확인)
 */
class EgovSecurityChainXssHeaderTest extends EgovTestAbstractSpringMvc {

	@Resource(name = "springSecurityFilterChain")
	private FilterChainProxy springSecurityFilterChain;

	@Test
	@DisplayName("Spring Security 필터 체인 응답의 X-XSS-Protection 은 0 이다")
	void xssProtectionHeaderIsZero() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/uat/uia/egovLoginUsr.do");
		request.setServletPath("/uat/uia/egovLoginUsr.do");
		MockHttpServletResponse response = new MockHttpServletResponse();

		springSecurityFilterChain.doFilter(request, response, new MockFilterChain());

		assertEquals("0", response.getHeader("X-XSS-Protection"));
	}

}
