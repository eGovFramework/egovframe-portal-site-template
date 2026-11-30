package egovframework.com.cmm.util;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter.HeaderValue;

/**
 * Spring Security 가 기록하는 X-XSS-Protection 헤더 값을 0 으로 바꾼다.
 * <p>
 * 실행환경 4.3.x 의 보안 간소화 설정(egov-security:config xssProtection="true")은
 * {@code <xss-protection enabled="true" block="true"/>} 를 생성하여 {@code 1; mode=block} 을 기록한다.
 * 브라우저 XSS 필터(XSS Auditor)는 폐기되었고 오히려 정보 노출(XS-Leak)에 악용될 수 있으므로
 * 5.1.0(Spring Security 6) 기본값 및 OWASP Secure Headers 권고와 같이 {@code 0} 을 기록한다.
 * Spring Security 가 직접 응답하는 경우(로그인 화면 redirect, 접근 거부 등)에도 같은 값이 되도록
 * web.xml 의 EgovSecurityHeaderFilter 와 함께 적용한다.
 * </p>
 * <p>context-security.xml (egov-security:config 와 같은 Root Context) 에 빈으로 등록한다.</p>
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 *   수정일      수정자          수정내용
 *  -------    --------    ---------------------------
 *  2026.11.30  유지보수          최초 생성
 * </pre>
 */
public class EgovXssProtectionHeaderPostProcessor implements BeanPostProcessor {

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof XXssProtectionHeaderWriter) {
			((XXssProtectionHeaderWriter) bean).setHeaderValue(HeaderValue.DISABLED);
		}
		return bean;
	}

}
