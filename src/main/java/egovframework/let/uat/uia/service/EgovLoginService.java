package egovframework.let.uat.uia.service;

import egovframework.com.cmm.LoginVO;

/**
 * 일반 로그인을 처리하는 비즈니스 인터페이스 클래스
 *
 * <pre>
 * 2009.03.06 박지욱 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통서비스 개발팀 박지욱
 * @since 2009.03.06
 */
public interface EgovLoginService {

	/**
	 * 일반 로그인을 처리한다
	 * @param vo LoginVO
	 * @return LoginVO
	 */
	LoginVO actionLogin(LoginVO vo);
}
