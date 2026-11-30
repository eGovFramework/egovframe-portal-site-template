package egovframework.let.uat.uia.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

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
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import jakarta.servlet.Filter;

/**
 * 브리지 필터(EgovSpringSecurityLoginFilter)의 회원 상태 사전 확인을 거치지 않고
 * Spring Security 폼 로그인으로 직접 인증할 수 없는지 확인한다.
 *
 * <p>web.xml 과 같은 순서(egovSpringSecurityLoginFilter → springSecurityFilterChain)로 실제 루트·서블릿 컨텍스트를
 * 띄우고 HSQL 인메모리 DB 를 사용한다. 비밀번호는 테스트마다 임의로 만들어 DB 에만 넣고, 끝나면 원래 값으로 되돌린다.</p>
 */
@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextHierarchy({
		@ContextConfiguration(name = "root", locations = "classpath*:egovframework/spring/com/context-*.xml"),
		@ContextConfiguration(name = "action",
				locations = "file:src/main/webapp/WEB-INF/config/egovframework/springmvc/egov-com-servlet.xml") })
class EgovLoginBridgeBypassTest {

	private static final String LOGIN_ID = "user1";
	private static final String SUCCESS_URL = "/cmm/main/mainPage.do";

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;
	private JdbcTemplate jdbcTemplate;
	private Map<String, Object> original;
	private String password;

	@BeforeEach
	void setUp() {
		Filter loginFilter = context.getBean("egovSpringSecurityLoginFilter", Filter.class);
		Filter logoutFilter = context.getBean("egovSpringSecurityLogoutFilter", Filter.class);
		Filter securityFilterChain = context.getBean("springSecurityFilterChain", Filter.class);
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.addFilters(loginFilter, logoutFilter, securityFilterChain).build();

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
		MockHttpSession session = new MockHttpSession();
		MvcResult result = mockMvc.perform(loginForm(URI.create("/uat/uia/actionLogin.do"), session)
				.param("id", LOGIN_ID).param("password", password).param("userSe", "GNR")).andReturn();

		assertEquals(SUCCESS_URL, result.getResponse().getRedirectedUrl());
		assertNotNull(session.getAttribute("SPRING_SECURITY_CONTEXT"));
	}

	@Test
	@DisplayName("미승인 회원은 정상 경로로 로그인할 수 없다")
	void unapprovedMemberRejected() throws Exception {
		markUnapproved();
		MockHttpSession session = new MockHttpSession();
		MvcResult result = mockMvc.perform(loginForm(URI.create("/uat/uia/actionLogin.do"), session)
				.param("id", LOGIN_ID).param("password", password).param("userSe", "GNR")).andReturn();

		assertNotAuthenticated(result);
	}

	@Test
	@DisplayName("경로 일부를 퍼센트 인코딩해 브리지 필터를 건너뛰어도 인증되지 않는다")
	void encodedPathCannotBypassBridge() throws Exception {
		markUnapproved();
		MockHttpSession session = new MockHttpSession();
		// %61 = 'a' : Spring Security 는 디코딩한 경로로 매칭하지만 브리지 필터는 원본 URI 를 비교한다
		MvcResult result = mockMvc.perform(loginForm(URI.create("/uat/uia/%61ctionLogin.do"), session)
				.param("username", "GNR" + LOGIN_ID).param("password", password)).andReturn();

		assertNotAuthenticated(result);
	}

	@Test
	@DisplayName("username/password 를 직접 보내도 브리지 필터를 거치지 않은 요청은 인증되지 않는다")
	void directSecurityParametersOnOtherPathNotAuthenticated() throws Exception {
		markUnapproved();
		MockHttpSession session = new MockHttpSession();
		MvcResult result = mockMvc.perform(loginForm(URI.create("/uat/uia/actionLogin.do/"), session)
				.param("username", "GNR" + LOGIN_ID).param("password", password)).andReturn();

		assertNotAuthenticated(result);
	}

	private void markUnapproved() {
		jdbcTemplate.update("UPDATE LETTNGNRLMBER SET MBER_STTUS = 'A' WHERE MBER_ID = ?", LOGIN_ID);
	}

	/** 로그인 화면을 먼저 열어 세션 CSRF 토큰을 받은 뒤, 그 토큰으로 로그인 POST 요청을 만든다. */
	private MockHttpServletRequestBuilder loginForm(URI uri, MockHttpSession session) throws Exception {
		MvcResult page = mockMvc.perform(get("/uat/uia/egovLoginUsr.do").session(session)).andReturn();
		CsrfToken token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
		assertNotNull(token, "로그인 화면 요청에서 CSRF 토큰을 받지 못했다");
		return post(uri).session(session).param(token.getParameterName(), token.getToken());
	}

	private static void assertNotAuthenticated(MvcResult result) {
		Object securityContext = result.getRequest().getSession().getAttribute("SPRING_SECURITY_CONTEXT");
		assertNull(securityContext,
				"브리지 필터를 거치지 않은 요청이 인증됐다 (redirect=" + result.getResponse().getRedirectedUrl() + ")");
	}
}
