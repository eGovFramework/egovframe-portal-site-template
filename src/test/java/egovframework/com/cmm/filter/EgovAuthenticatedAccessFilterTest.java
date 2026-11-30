package egovframework.com.cmm.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 허용 목록(permitAllList) 외 URL 은 로그인이 필요하다. (web.xml 에 등록된 실제 설정값으로 검증)
 */
class EgovAuthenticatedAccessFilterTest {

	private static final String CONTEXT_PATH = "/app";
	private static final String LOGIN_URL = "/uat/uia/egovLoginUsr.do";

	private EgovAuthenticatedAccessFilter filter;

	@BeforeEach
	void setUp() throws Exception {
		String webXml = new String(Files.readAllBytes(Paths.get("src/main/webapp/WEB-INF/web.xml")), StandardCharsets.UTF_8);
		MockFilterConfig config = new MockFilterConfig("egovAuthenticatedAccessFilter");
		config.addInitParameter("loginUrl", initParam(webXml, "loginUrl"));
		config.addInitParameter("permitAllList", initParam(webXml, "permitAllList"));
		filter = new EgovAuthenticatedAccessFilter();
		filter.init(config);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	/** web.xml 의 egovAuthenticatedAccessFilter 선언에서 init-param 값을 읽는다. */
	private static String initParam(String webXml, String name) {
		Matcher filterBlock = Pattern.compile(
				"<filter>(?:(?!</filter>).)*EgovAuthenticatedAccessFilter(?:(?!</filter>).)*</filter>", Pattern.DOTALL)
				.matcher(webXml);
		assertTrue(filterBlock.find(), "web.xml 에 egovAuthenticatedAccessFilter 가 등록돼 있어야 한다.");
		Matcher param = Pattern.compile(
				"<param-name>\\s*" + name + "\\s*</param-name>\\s*<param-value>([^<]+)</param-value>", Pattern.DOTALL)
				.matcher(filterBlock.group());
		assertTrue(param.find(), "init-param '" + name + "' 이 있어야 한다.");
		return param.group(1).trim();
	}

	private MockFilterChain doFilter(String path, MockHttpServletResponse response) throws IOException, ServletException {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", CONTEXT_PATH + path);
		request.setContextPath(CONTEXT_PATH);
		request.setServletPath(path);
		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(request, response, chain);
		return chain;
	}

	private void assertRedirectedToLogin(String path) throws IOException, ServletException {
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = doFilter(path, response);
		assertNull(chain.getRequest(), path + " : 요청이 다음 필터로 전달되면 안 된다.");
		assertEquals(CONTEXT_PATH + LOGIN_URL, response.getRedirectedUrl(), path);
	}

	private void assertPassed(String path) throws IOException, ServletException {
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = doFilter(path, response);
		assertNotNull(chain.getRequest(), path + " : 요청이 다음 필터로 전달돼야 한다.");
		assertNull(response.getRedirectedUrl(), path);
	}

	private static void loginAsAnonymous() {
		SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken("key", "anonymousUser",
				AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));
	}

	private static void loginAsUser() {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("user", "N/A",
				AuthorityUtils.createAuthorityList("ROLE_USER")));
	}

	@Test
	@DisplayName("비로그인 : 허용 목록에 없는 URL 은 로그인 화면으로 이동한다")
	void unauthenticatedIsRedirected() throws Exception {
		assertRedirectedToLogin("/cmm/fms/FileDown.do");
		assertRedirectedToLogin("/EgovPageLink.do");
		assertRedirectedToLogin("/index.jsp");
		assertRedirectedToLogin("/");
		assertRedirectedToLogin("/cmm/mainX/mainPage.do");
	}

	@Test
	@DisplayName("익명 사용자(AnonymousAuthenticationToken)도 허용 목록에 없는 URL 은 로그인 화면으로 이동한다")
	void anonymousIsRedirected() throws Exception {
		loginAsAnonymous();
		assertRedirectedToLogin("/cmm/fms/FileDown.do");
		assertRedirectedToLogin("/cop/bbs/selectBoardList.do");
	}

	@Test
	@DisplayName("비로그인 : 허용 목록(로그인·메인·메뉴·정적 자원)은 접근할 수 있다")
	void permitAllListIsOpen() throws Exception {
		assertPassed("/uat/uia/egovLoginUsr.do");
		assertPassed("/cmm/main/mainPage.do");
		assertPassed("/sym/mms/EgovMainMenuHead.do");
		assertPassed("/css/common.css");
		assertPassed("/js/EgovMultiFile.js");
		assertPassed("/images/sub/logo.png");
		loginAsAnonymous();
		assertPassed("/cmm/main/mainPage.do");
	}

	@Test
	@DisplayName("로그인 사용자는 허용 목록 외 URL 도 통과한다 (URL 권한은 Spring Security 가 판단)")
	void authenticatedPasses() throws Exception {
		loginAsUser();
		assertPassed("/cmm/fms/FileDown.do");
		assertPassed("/cop/bbs/selectBoardList.do");
	}

	@Test
	@DisplayName("loginUrl 이 없으면 기동에 실패한다")
	void loginUrlRequired() {
		assertThrows(ServletException.class, () -> new EgovAuthenticatedAccessFilter().init(new MockFilterConfig()));
	}

}
