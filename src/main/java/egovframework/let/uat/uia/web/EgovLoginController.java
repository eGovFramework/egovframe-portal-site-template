package egovframework.let.uat.uia.web;

import java.io.IOException;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.servlet.Filter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.egovframe.rte.fdl.security.userdetails.util.EgovUserDetailsHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.config.BeanIds;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import egovframework.com.cmm.EgovMessageSource;
import egovframework.com.cmm.LoginVO;
import egovframework.let.uat.uia.service.EgovLoginService;

/**
 * 일반 로그인을 처리하는 컨트롤러 클래스
 * @author 공통서비스 개발팀 박지욱
 * @since 2009.03.06
 * @version 1.0
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 *   수정일      수정자          수정내용
 *  -------    --------    ---------------------------
 *  2009.03.06  박지욱          최초 생성
 *  2011.08.31  JJY            경량환경 템플릿 커스터마이징버전 생성
 *  2026.06.15  유지보수          Spring Security 로그인/로그아웃 필터 분리 (인증 우회 조치)
 *  2026.11.08  유지보수          4.3.2 다운그레이드 : egov-security XML 설정 기반으로 전환,
 *                              컨트롤러가 Spring Security 로그인/로그아웃 필터를 직접 호출(4.3.x 방식)
 *
 *  </pre>
 */
@Controller
public class EgovLoginController {

	/** Spring Security 폼 로그인 필터의 사용자명 파라미터 (egov-security 기본값) */
	private static final String SECURITY_USERNAME_PARAMETER = "egov_security_username";

	/** Spring Security 폼 로그인 필터의 비밀번호 파라미터 (egov-security 기본값) */
	private static final String SECURITY_PASSWORD_PARAMETER = "egov_security_password";

	/** Spring Security 로그아웃 필터 URL (egov-security 기본값) */
	private static final String SECURITY_LOGOUT_PATH = "/egov_security_logout";

	/**
	 * 컨트롤러가 사전 검증(회원 상태·BCrypt 비밀번호)을 마친 요청에만 설정하는 요청 속성.
	 * 폼 로그인 필터는 이 속성이 있는 요청만 인증 처리하므로 외부에서 필터 URL 로 직접 POST 하여
	 * 사전 검증을 우회할 수 없다.
	 */
	private static final String LOGIN_BRIDGE_ATTRIBUTE = EgovLoginController.class.getName() + ".SECURITY_LOGIN";

	/** EgovLoginService */
	@Resource(name = "loginService")
	private EgovLoginService loginService;

	/** EgovMessageSource */
	@Resource(name = "egovMessageSource")
	EgovMessageSource egovMessageSource;

	/** Root Context (context-security.xml 의 springSecurityFilterChain 조회용) */
	@Autowired
	private ApplicationContext applicationContext;

	/** 폼 로그인 필터의 인증 대상 요청 매처 설정 여부 */
	private volatile boolean loginFilterInitialized;

	/**
	 * 기동 시점에 폼 로그인 필터의 인증 대상을 이 컨트롤러를 거친(사전 검증된) 요청으로 제한한다.
	 * (첫 로그인 전에 필터 기본 URL 로 직접 인증하는 것을 막기 위해 요청 시점이 아닌 기동 시점에 설정)
	 */
	@PostConstruct
	public void initLoginFilterOnStartup() {
		UsernamePasswordAuthenticationFilter springSecurity = getSecurityFilter(UsernamePasswordAuthenticationFilter.class);
		if (springSecurity != null) {
			initLoginFilter(springSecurity);
		}
	}

	/**
	 * 로그인 화면으로 들어간다
	 */
	@RequestMapping(value = "/uat/uia/egovLoginUsr.do")
	public String loginUsrView(@ModelAttribute("loginVO") LoginVO loginVO, HttpServletRequest request,
			HttpServletResponse response, ModelMap model) {
		String message = request.getParameter("loginMessage");
		if (message != null) {
			if ("expired".equals(message)) {
				model.addAttribute("message", egovMessageSource.getMessage("fail.common.login"));
			} else {
				model.addAttribute("message", message);
			}
		} else if (request.getParameter("login_error") != null) {
			// egov-security loginFailureUrl(/uat/uia/egovLoginUsr.do?login_error=1)
			model.addAttribute("message", egovMessageSource.getMessage("fail.common.login"));
		}
		return "uat/uia/EgovLoginUsr";
	}

	/**
	 * 일반(스프링 시큐리티) 로그인을 처리한다.
	 * 1. loginService 로 회원 상태와 BCrypt 비밀번호를 사전 확인한 뒤
	 * 2. Spring Security UsernamePasswordAuthenticationFilter 를 직접 호출하여 인증·세션(동시 세션 제어)을 처리한다.
	 *    성공 시 successHandler 가 defaultTargetUrl 로, 실패 시 EgovLoginFailHandler 가 loginFailureUrl 로 redirect 한다.
	 * @param loginVO - 아이디, 비밀번호가 담긴 LoginVO
	 */
	@RequestMapping(value = "/uat/uia/actionLogin.do", method = RequestMethod.POST)
	public String actionLogin(@ModelAttribute("loginVO") LoginVO loginVO, HttpServletRequest request,
			HttpServletResponse response, ModelMap model) throws IOException, ServletException {

		String rawPassword = loginVO.getPassword();
		if (!StringUtils.hasText(loginVO.getId()) || !StringUtils.hasText(rawPassword)) {
			return loginFailure(request, model);
		}
		if (!StringUtils.hasText(loginVO.getUserSe())) {
			loginVO.setUserSe("GNR");
		}

		// 1. 일반 로그인 처리 (회원 상태 확인 + BCrypt 비밀번호 비교)
		LoginVO resultVO = loginService.actionLogin(loginVO);
		if (resultVO == null || !StringUtils.hasText(resultVO.getId())) {
			return loginFailure(request, model);
		}

		// 2. Spring Security 연동 : 폼 로그인 필터 직접 호출 (username = USER_SE + USER_ID, password = 입력 비밀번호)
		UsernamePasswordAuthenticationFilter springSecurity = getSecurityFilter(UsernamePasswordAuthenticationFilter.class);
		if (springSecurity == null) {
			throw new IllegalStateException("No UsernamePasswordAuthenticationFilter");
		}
		initLoginFilter(springSecurity);

		request.setAttribute(LOGIN_BRIDGE_ATTRIBUTE, Boolean.TRUE);
		try {
			springSecurity.doFilter(
					new RequestWrapperForSecurity(request, resultVO.getUserSe() + resultVO.getId(), rawPassword),
					response, null);
		} finally {
			request.removeAttribute(LOGIN_BRIDGE_ATTRIBUTE);
		}

		// 3. 인증 결과에 따라 세션 정보 정리 (응답은 필터의 success/failure handler 가 이미 처리)
		if (Boolean.TRUE.equals(EgovUserDetailsHelper.isAuthenticated())) {
			Object principal = EgovUserDetailsHelper.getAuthenticatedUser();
			if (principal instanceof LoginVO) {
				request.getSession().setAttribute("loginVO", principal);
			}
		} else {
			clearLoginSession(request);
		}
		return null;
	}

	/**
	 * 로그인 후 메인화면으로 들어간다
	 */
	@RequestMapping(value = "/uat/uia/actionMain.do")
	public String actionMain(ModelMap model) {
		Boolean isAuthenticated = EgovUserDetailsHelper.isAuthenticated();
		if (!isAuthenticated) {
			model.addAttribute("message", egovMessageSource.getMessage("fail.common.login"));
			return "uat/uia/EgovLoginUsr";
		}

		return "redirect:/cmm/main/mainPage.do";
	}

	/**
	 * 로그아웃한다.
	 * CSRF 토큰이 포함된 POST 요청만 허용하며, Spring Security LogoutFilter(/egov_security_logout) 를 직접 호출하여
	 * 세션 무효화·SecurityContext 정리 후 logoutSuccessUrl 로 redirect 한다.
	 */
	@RequestMapping(value = "/uat/uia/actionLogout.do", method = RequestMethod.POST)
	public String actionLogout(HttpServletRequest request, HttpServletResponse response)
			throws IOException, ServletException {
		clearLoginSession(request);

		LogoutFilter logoutFilter = getSecurityFilter(LogoutFilter.class);
		if (logoutFilter == null) {
			throw new IllegalStateException("No LogoutFilter");
		}
		logoutFilter.doFilter(new RequestWrapperForLogout(request, SECURITY_LOGOUT_PATH), response, null);
		return null;
	}

	private String loginFailure(HttpServletRequest request, ModelMap model) {
		clearLoginSession(request);
		model.addAttribute("message", egovMessageSource.getMessage("fail.common.login"));
		return "uat/uia/EgovLoginUsr";
	}

	private static void clearLoginSession(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.removeAttribute("loginVO");
			session.removeAttribute("accessUser");
			session.removeAttribute("menuNo");
		}
	}

	/**
	 * 폼 로그인 필터가 이 컨트롤러를 거친(사전 검증된) 요청만 인증하도록 요청 매처와 파라미터명을 설정한다.
	 */
	private void initLoginFilter(UsernamePasswordAuthenticationFilter springSecurity) {
		if (loginFilterInitialized) {
			return;
		}
		synchronized (this) {
			if (loginFilterInitialized) {
				return;
			}
			springSecurity.setUsernameParameter(SECURITY_USERNAME_PARAMETER);
			springSecurity.setPasswordParameter(SECURITY_PASSWORD_PARAMETER);
			springSecurity.setRequiresAuthenticationRequestMatcher(new RequestMatcher() {
				@Override
				public boolean matches(HttpServletRequest request) {
					return Boolean.TRUE.equals(request.getAttribute(LOGIN_BRIDGE_ATTRIBUTE));
				}
			});
			loginFilterInitialized = true;
		}
	}

	/**
	 * springSecurityFilterChain(FilterChainProxy) 에 등록된 필터 중 지정 타입의 필터를 찾는다.
	 */
	private <T extends Filter> T getSecurityFilter(Class<T> filterType) {
		if (!applicationContext.containsBean(BeanIds.SPRING_SECURITY_FILTER_CHAIN)) {
			return null;
		}
		FilterChainProxy filterChainProxy = applicationContext.getBean(BeanIds.SPRING_SECURITY_FILTER_CHAIN,
				FilterChainProxy.class);
		for (SecurityFilterChain chain : filterChainProxy.getFilterChains()) {
			List<Filter> filters = chain.getFilters();
			for (Filter filter : filters) {
				if (filterType.isInstance(filter)) {
					return filterType.cast(filter);
				}
			}
		}
		return null;
	}

	/**
	 * 로그인 화면 파라미터(id, password, userSe)를 Spring Security 폼 로그인 파라미터로 변환하는 요청 래퍼
	 */
	private static final class RequestWrapperForSecurity extends HttpServletRequestWrapper {
		private final String username;
		private final String password;

		RequestWrapperForSecurity(HttpServletRequest request, String username, String password) {
			super(request);
			this.username = username;
			this.password = password;
		}

		@Override
		public String getParameter(String name) {
			if (SECURITY_USERNAME_PARAMETER.equals(name)) {
				return username;
			}
			if (SECURITY_PASSWORD_PARAMETER.equals(name)) {
				return password;
			}
			return super.getParameter(name);
		}
	}

	/**
	 * 로그아웃 요청(/uat/uia/actionLogout.do)을 Spring Security 로그아웃 URL 로 보이게 하는 요청 래퍼
	 */
	private static final class RequestWrapperForLogout extends HttpServletRequestWrapper {
		private final String logoutPath;

		RequestWrapperForLogout(HttpServletRequest request, String logoutPath) {
			super(request);
			this.logoutPath = logoutPath;
		}

		@Override
		public String getServletPath() {
			return logoutPath;
		}

		@Override
		public String getPathInfo() {
			return null;
		}

		@Override
		public String getRequestURI() {
			return getContextPath() + logoutPath;
		}
	}

}
