package egovframework.let.uss.sam.stp.service;

import java.util.List;

/**
 * 약관내용을 처리하는 서비스 클래스
 *
 * <pre>
 * 2009.04.01 박정규 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통서비스 개발팀 박정규
 * @since 2009.04.01
 */
public interface EgovStplatManageService {

    /**
	 * 약관정보 글을 조회한다.
	 * @return 조회한 글
	 */
	StplatManageVO selectStplatDetail(StplatManageVO vo);

    /**
	 * 약관정보 글 목록을 조회한다.
	 * @return 글 목록
	 */
	List<?> selectStplatList(StplatManageDefaultVO searchVO);

    /**
	 * 약관정보 글 총 갯수를 조회한다.
	 * @return 글 총 갯수
	 */
    int selectStplatListTotCnt(StplatManageDefaultVO searchVO);

	/**
	 * 약관정보 글을 등록한다.
	 */
    void insertStplatCn(StplatManageVO vo);


	/**
	 * 약관정보 글을 수정한다.
	 */
    void updateStplatCn(StplatManageVO vo);

	/**
	 * 약관정보 글을 삭제한다.
	 */
    void deleteStplatCn(StplatManageVO vo);


}
