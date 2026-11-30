package egovframework.com.cmm.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * 허용 목록(permitAllList)에 없는 URL 은 로그인한 사용자만 접근할 수 있도록 제한한다.
 * <p>
 * 실행환경 4.3.x 의 보안 간소화 설정(egov-security:config)은 DB 롤(LETTNROLEINFO) 패턴에 해당하지 않는 URL 을
 * 공개 자원으로 처리한다. 실행환경 5.x 는 {@code permitAllList} 에 없는 모든 URL 에 인증을 요구하므로
 * ({@code anyRequest().authenticated()}), 동일한 기본 정책을 이 필터로 적용한다.
 * </p>
 * <ul>
 * <li>web.xml 에서 springSecurityFilterChain 다음에 등록한다. (SecurityContext 가 설정된 뒤, DB 롤 기반 URL 인가 다음에 실행)</li>
 * <li>permitAllList : 인증 없이 접근할 수 있는 URL (Ant 패턴, 쉼표 구분). context-security.xml 의
 * {@code security="none"} 정적 자원은 SecurityContext 가 없으므로 반드시 포함한다.</li>
 * <li>loginUrl : 미인증 접근 시 이동할 로그인 화면 (context-security.xml 의 loginUrl 과 동일하게 유지)</li>
 * </ul>
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 *   수정일      수정자          수정내용
 *  -------    --------    ---------------------------
 *  2026.11.29  유지보수          최초 생성 (5.1.0 과 동일하게 허용 목록 외 URL 은 인증 필요)
 * </pre>
 */
public class EgovAuthenticatedAccessFilter implements Filter {

	private final AuthenticationTrustResolver trustResolver = new AuthenticationTrustResolverImpl();

	private final List<RequestMatcher> permitAllMatchers = new ArrayList<RequestMatcher>();

	private String loginUrl;

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		loginUrl = filterConfig.getInitParameter("loginUrl");
		if (loginUrl == null || loginUrl.trim().isEmpty()) {
			throw new ServletException("EgovAuthenticatedAccessFilter : init-param 'loginUrl' is required.");
		}
		loginUrl = loginUrl.trim();

		String permitAllList = filterConfig.getInitParameter("permitAllList");
		if (permitAllList != null) {
			for (String pattern : permitAllList.split(",")) {
				String trimmed = pattern.trim();
				if (!trimmed.isEmpty()) {
					permitAllMatchers.add(new AntPathRequestMatcher(trimmed));
				}
			}
		}
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
			HttpServletRequest httpRequest = (HttpServletRequest) request;
			if (!isPermitted(httpRequest) && !isAuthenticated()) {
				((HttpServletResponse) response).sendRedirect(httpRequest.getContextPath() + loginUrl);
				return;
			}
		}
		chain.doFilter(request, response);
	}

	private boolean isPermitted(HttpServletRequest request) {
		for (RequestMatcher matcher : permitAllMatchers) {
			if (matcher.matches(request)) {
				return true;
			}
		}
		return false;
	}

	/** 익명 사용자(AnonymousAuthenticationToken)는 인증되지 않은 것으로 본다. */
	private boolean isAuthenticated() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null && authentication.isAuthenticated() && !trustResolver.isAnonymous(authentication);
	}

	@Override
	public void destroy() {
		// Servlet 3.1 Filter 는 default 메서드가 없으므로 명시 구현
	}

}
