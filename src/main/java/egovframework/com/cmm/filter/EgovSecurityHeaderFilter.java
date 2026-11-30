package egovframework.com.cmm.filter;

import java.io.IOException;
import java.util.Locale;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 보안 응답 헤더를 화면 처리 전에 기록한다.
 * <p>
 * Spring Security 는 보안 헤더를 응답 커밋 시점에 기록하는데, JSP 가 {@code <c:import url="/xxx.do"/>} 로
 * 내부 화면을 포함하면 include 처리 중에 기록이 시도되어 서블릿 컨테이너가 이를 무시한다(include 중 헤더 설정 불가).
 * 그 결과 헤더가 누락되므로 include 가 시작되기 전인 이 필터에서 동일한 헤더를 먼저 기록한다.
 * web.xml 에서 springSecurityFilterChain 다음에 등록하며, 값(init-param)은 context-security.xml
 * (egov-security:config) 의 sniff, xframeOptions, xssProtection 설정과 동일하게 유지한다.
 * </p>
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 *   수정일      수정자          수정내용
 *  -------    --------    ---------------------------
 *  2026.11.27  유지보수          최초 생성 (include 화면의 보안 헤더 누락 조치)
 *  2026.11.30  유지보수          X-XSS-Protection 값을 0 으로 변경 (5.1.0 / Spring Security 6 기본값, OWASP 권고)
 * </pre>
 */
public class EgovSecurityHeaderFilter implements Filter {

	/** X-Content-Type-Options: nosniff 기록 여부 (sniff) */
	private boolean contentTypeOptions = true;
	/** X-Frame-Options 값 (xframeOptions), null 이면 기록하지 않음 */
	private String frameOptions = "DENY";
	/** X-XSS-Protection: 0 기록 여부 (xssProtection) */
	private boolean xssProtection = true;

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		contentTypeOptions = booleanParam(filterConfig, "sniff");
		xssProtection = booleanParam(filterConfig, "xssProtection");
		// 표준프레임워크 보안 설정과 동일한 해석 : SAMEORIGIN, DISABLE(미기록), 그 외는 DENY
		String xframe = filterConfig.getInitParameter("xframeOptions");
		xframe = xframe == null ? "" : xframe.trim().toUpperCase(Locale.ROOT);
		if ("SAMEORIGIN".equals(xframe)) {
			frameOptions = "SAMEORIGIN";
		} else if ("DISABLE".equals(xframe)) {
			frameOptions = null;
		} else {
			frameOptions = "DENY";
		}
	}

	private static boolean booleanParam(FilterConfig filterConfig, String name) {
		String value = filterConfig.getInitParameter(name);
		return value == null || Boolean.parseBoolean(value.trim());
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
			// 화면 처리(응답 커밋·include) 전에 기록해야 적용된다.
			writeSecurityHeaders((HttpServletRequest) request, (HttpServletResponse) response);
		}
		chain.doFilter(request, response);
	}

	private void writeSecurityHeaders(HttpServletRequest request, HttpServletResponse response) {
		if (contentTypeOptions) {
			response.setHeader("X-Content-Type-Options", "nosniff");
		}
		if (frameOptions != null) {
			response.setHeader("X-Frame-Options", frameOptions);
		}
		if (xssProtection) {
			// 브라우저 XSS 필터(XSS Auditor)는 폐기되었고 오히려 정보 노출(XS-Leak)에 악용될 수 있으므로 비활성화(0) 를 명시한다.
			// 5.1.0(Spring Security 6) 기본값 및 OWASP Secure Headers 권고와 동일. XSS 방어는 출력 이스케이프·HTMLTagFilter 가 담당
			response.setHeader("X-XSS-Protection", "0");
		}
		if (request.getRequestURI().endsWith(".do")) {
			response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
			response.setHeader("Pragma", "no-cache");
			response.setDateHeader("Expires", 0);
		}
	}

	@Override
	public void destroy() {
		// Servlet 3.1 Filter 는 default 메서드가 없으므로 명시 구현
	}

}
