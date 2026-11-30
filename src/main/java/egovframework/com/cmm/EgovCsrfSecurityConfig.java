package egovframework.com.cmm;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import org.egovframe.rte.fdl.security.config.EgovSecurityConfig;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.BeanIds;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.ReflectionUtils;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import egovframework.let.uat.uia.filter.EgovSpringSecurityLoginFilter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet ApplicationContext용 Spring Security 필터 체인 및 CSRF 토큰 노출 필터 구성.
 * <p>
 * Root Context의 {@link org.egovframe.rte.fdl.security.config.EgovSecurityConfiguration}에서
 * 생성한 {@link SecurityFilterChain}(CSRF 포함)을 {@link FilterChainProxy}로 노출하고,
 * {@code csrf=true}일 때 CSRF 토큰을 JSP/AJAX에서 사용할 수 있도록 {@code _csrf} 요청 속성으로 노출한다.
 * </p>
 * <p>
 * 폼 로그인 필터는 {@link EgovSpringSecurityLoginFilter}가 회원 상태(승인 여부)를 사전 확인한 요청만 인증하도록 제한한다.
 * 기본 매처는 디코딩한 경로로 loginProcessUrl 을 비교하므로, 원본 URI 를 비교하는 브리지 필터와 판단이 어긋나는
 * 경로(예: {@code /uat/uia/%61ctionLogin.do})로 직접 인증해 사전 확인을 우회할 수 있었다.
 * </p>
 */
@Configuration
public class EgovCsrfSecurityConfig {

	@Bean(name = { BeanIds.SPRING_SECURITY_FILTER_CHAIN, BeanIds.FILTER_CHAIN_PROXY })
	public FilterChainProxy springSecurityFilterChain(SecurityFilterChain securityFilterChain) {
		return new FilterChainProxy(List.of(securityFilterChain));
	}

	/**
	 * 폼 로그인 필터의 인증 대상을 브리지 필터가 표시한 요청으로 제한한다.
	 * 실제 필터 체인 프록시(springSecurityFilterChain)는 Spring Security 가 만드는 빈일 수 있으므로,
	 * 프록시가 아니라 {@link SecurityFilterChain} 빈 자체를 후처리한다.
	 */
	@Bean
	public static FormLoginRestrictionPostProcessor egovFormLoginRestrictionPostProcessor() {
		return new FormLoginRestrictionPostProcessor();
	}

	/**
	 * SecurityFilterChain 의 폼 로그인 필터마다 기존 인증 대상 매처에 "사전 확인 통과 요청" 조건을 AND 로 추가한다.
	 * <p>
	 * 실행환경 체인에는 UsernamePasswordAuthenticationFilter 가 2개(formLogin 설정 필터, 기본값 필터) 있으므로
	 * 매처를 통째로 바꾸면 다른 필터가 먼저 인증해 버린다. 기존 매처를 유지해야 하는데 공개 getter 가 없어
	 * 필드를 직접 읽는다. 필드를 찾지 못하거나 한 곳에도 적용하지 못하면 기동을 중단한다(fail-closed).
	 * </p>
	 */
	static final class FormLoginRestrictionPostProcessor implements BeanPostProcessor, SmartInitializingSingleton {

		private static final RequestMatcher VERIFIED_LOGIN_REQUEST = request -> Boolean.TRUE
				.equals(request.getAttribute(EgovSpringSecurityLoginFilter.VERIFIED_LOGIN_ATTRIBUTE));

		private boolean applied;

		@Override
		public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
			if (bean instanceof SecurityFilterChain securityFilterChain) {
				for (Filter filter : securityFilterChain.getFilters()) {
					if (filter instanceof UsernamePasswordAuthenticationFilter loginFilter) {
						RequestMatcher original = currentMatcher(loginFilter);
						loginFilter.setRequiresAuthenticationRequestMatcher(
								new AndRequestMatcher(original, VERIFIED_LOGIN_REQUEST));
						applied = true;
					}
				}
			}
			return bean;
		}

		private static RequestMatcher currentMatcher(AbstractAuthenticationProcessingFilter filter) {
			Field field = ReflectionUtils.findField(AbstractAuthenticationProcessingFilter.class,
					"requiresAuthenticationRequestMatcher", RequestMatcher.class);
			if (field == null) {
				throw new IllegalStateException(
						"AbstractAuthenticationProcessingFilter.requiresAuthenticationRequestMatcher 필드를 찾지 못해 로그인 사전 확인 우회 방지를 적용하지 못했습니다.");
			}
			ReflectionUtils.makeAccessible(field);
			RequestMatcher matcher = (RequestMatcher) ReflectionUtils.getField(field, filter);
			if (matcher == null) {
				throw new IllegalStateException("폼 로그인 필터의 인증 대상 매처가 없습니다.");
			}
			return matcher;
		}

		@Override
		public void afterSingletonsInstantiated() {
			if (!applied) {
				throw new IllegalStateException(
						"SecurityFilterChain 에서 UsernamePasswordAuthenticationFilter 를 찾지 못해 로그인 사전 확인 우회 방지를 적용하지 못했습니다.");
			}
		}
	}

	@Bean(name = "egovCsrfTokenAttributeFilter")
	public Filter egovCsrfTokenAttributeFilter(EgovSecurityConfig egovSecurityConfig) {
		return new CsrfTokenAttributeFilter(egovSecurityConfig);
	}

	private static final class CsrfTokenAttributeFilter extends OncePerRequestFilter {

		private final EgovSecurityConfig egovSecurityConfig;
		private final HttpSessionCsrfTokenRepository csrfTokenRepository = new HttpSessionCsrfTokenRepository();

		private CsrfTokenAttributeFilter(EgovSecurityConfig egovSecurityConfig) {
			this.egovSecurityConfig = egovSecurityConfig;
		}

		@Override
		protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
				throws ServletException, IOException {

			if (egovSecurityConfig.isCsrf()) {
				exposeCsrfToken(request, csrfTokenRepository);
			}

			filterChain.doFilter(request, response);
		}

		private static void exposeCsrfToken(HttpServletRequest request, HttpSessionCsrfTokenRepository repository) {
			CsrfToken csrfToken = resolveCsrfToken(request, repository);
			if (csrfToken != null) {
				request.setAttribute("_csrf", csrfToken);
				request.setAttribute(csrfToken.getParameterName(), csrfToken);
				request.setAttribute(CsrfToken.class.getName(), csrfToken);
			}
		}

		private static CsrfToken resolveCsrfToken(HttpServletRequest request, HttpSessionCsrfTokenRepository repository) {
			Object csrfAttribute = request.getAttribute("_csrf");
			if (csrfAttribute instanceof CsrfToken token) {
				return token;
			}

			Object tokenAttribute = request.getAttribute(CsrfToken.class.getName());
			if (tokenAttribute instanceof CsrfToken token) {
				return token;
			}

			return repository.loadToken(request);
		}
	}

}
