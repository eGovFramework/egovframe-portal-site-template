package egovframework.let.uat.uia.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

import javax.servlet.Filter;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * 로그인 컨트롤러(EgovLoginController)의 회원 상태 사전 확인을 거치지 않고
 * Spring Security 폼 로그인 필터로 직접 인증할 수 없는지 확인한다.
 *
 * <p>실제 루트(context-security.xml 포함)·서블릿 컨텍스트를 띄우고 HSQL 인메모리 DB 를 사용한다.
 * web.xml 과 같이 springSecurityFilterChain 을 거쳐 요청한다. 비밀번호는 테스트마다 임의로 만들어 DB 에만 넣고,
 * 끝나면 원래 값으로 되돌린다.</p>
 */
@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ActiveProfiles("web-integration")
@ContextHierarchy({
		@ContextConfiguration(name = "root", locations = "classpath*:egovframework/spring/com/context-*.xml"),
		@ContextConfiguration(name = "action",
				locations = "file:src/main/webapp/WEB-INF/config/egovframework/springmvc/egov-com-servlet.xml") })
class EgovLoginBridgeBypassTest {

	private static final String LOGIN_ID = "user1";
	private static final String SECURITY_CONTEXT = "SPRING_SECURITY_CONTEXT";
	private static final String SUCCESS_URL = "/cmm/main/mainPage.do";

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;
	private JdbcTemplate jdbcTemplate;
	private Map<String, Object> original;
	private String password;

	@BeforeEach
	void setUp() {
		Filter securityFilterChain = context.getBean("springSecurityFilterChain", Filter.class);
		mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilterChain).build();

		jdbcTemplate = new JdbcTemplate(context.getBean("egov.dataSource", DataSource.class));
		original = jdbcTemplate.queryForMap("SELECT PASSWORD, MBER_STTUS FROM LETTNGNRLMBER WHERE MBER_ID = ?", LOGIN_ID);
		password = UUID.randomUUID().toString();
		jdbcTemplate.update("UPDATE LETTNGNRLMBER SET PASSWORD = ?, MBER_STTUS = 'P' WHERE MBER_ID = ?",
				new BCryptPasswordEncoder().encode(password), LOGIN_ID);
	}

	@AfterEach
	void tearDown() {
		jdbcTemplate.update("UPDATE LETTNGNRLMBER SET PASSWORD = ?, MBER_STTUS = ? WHERE MBER_ID = ?",
				original.get("PASSWORD"), original.get("MBER_STTUS"), LOGIN_ID);
	}

	@Test
	@DisplayName("승인된 회원은 로그인 화면의 정상 경로로 로그인된다")
	void normalLoginSucceeds() throws Exception {
		MvcResult result = mockMvc.perform(loginForm(URI.create("/uat/uia/actionLogin.do"))
				.param("id", LOGIN_ID).param("password", password).param("userSe", "GNR")).andReturn();

		assertEquals(SUCCESS_URL, result.getResponse().getRedirectedUrl());
		HttpSession session = result.getRequest().getSession(false);
		assertNotNull(session, "로그인 후 세션이 없다");
		assertNotNull(session.getAttribute(SECURITY_CONTEXT), "정상 로그인이 되지 않았다");
	}

	@Test
	@DisplayName("미승인 회원은 정상 경로로 로그인할 수 없다")
	void unapprovedMemberRejected() throws Exception {
		markUnapproved();
		assertNotAuthenticated(mockMvc.perform(loginForm(URI.create("/uat/uia/actionLogin.do"))
				.param("id", LOGIN_ID).param("password", password).param("userSe", "GNR")).andReturn());
	}

	@Test
	@DisplayName("폼 로그인 필터 기본 URL 로 직접 보내도 인증되지 않는다")
	void directFilterUrlsNotAuthenticated() throws Exception {
		markUnapproved();
		for (String url : new String[] { "/egov_security_login", "/login", "/j_spring_security_check" }) {
			assertNotAuthenticated(mockMvc.perform(securityParams(loginForm(URI.create(url)))).andReturn());
		}
	}

	@Test
	@DisplayName("경로 일부를 퍼센트 인코딩해도 사전 확인을 건너뛰어 인증되지 않는다")
	void encodedPathCannotBypassPrecheck() throws Exception {
		markUnapproved();
		// %61 = 'a'
		assertNotAuthenticated(mockMvc.perform(securityParams(loginForm(URI.create("/uat/uia/%61ctionLogin.do")))
				.param("id", LOGIN_ID).param("password", password).param("userSe", "GNR")).andReturn());
	}

	private MockHttpServletRequestBuilder securityParams(MockHttpServletRequestBuilder builder) {
		return builder.param("egov_security_username", "GNR" + LOGIN_ID).param("egov_security_password", password)
				.param("username", "GNR" + LOGIN_ID).param("password", password);
	}

	private void markUnapproved() {
		jdbcTemplate.update("UPDATE LETTNGNRLMBER SET MBER_STTUS = 'A' WHERE MBER_ID = ?", LOGIN_ID);
	}

	/** 로그인 화면을 먼저 열어 세션 CSRF 토큰을 받은 뒤, 그 토큰으로 로그인 POST 요청을 만든다. */
	private MockHttpServletRequestBuilder loginForm(URI uri) throws Exception {
		MockHttpSession session = new MockHttpSession();
		MvcResult page = mockMvc.perform(get("/uat/uia/egovLoginUsr.do").session(session)).andReturn();
		CsrfToken token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
		assertNotNull(token, "로그인 화면 요청에서 CSRF 토큰을 받지 못했다");
		return post(uri).session(session).param(token.getParameterName(), token.getToken());
	}

	private static void assertNotAuthenticated(MvcResult result) {
		HttpSession session = result.getRequest().getSession(false);
		Object securityContext = session == null ? null : session.getAttribute(SECURITY_CONTEXT);
		assertNull(securityContext, "사전 확인을 거치지 않은 요청이 인증됐다 (" + result.getRequest().getRequestURI()
				+ ", redirect=" + result.getResponse().getRedirectedUrl() + ")");
	}
}
