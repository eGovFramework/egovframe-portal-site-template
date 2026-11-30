package egovframework.let.uss.olh.faq.service;

import java.util.List;

/**
 * FAQ를 처리하는 서비스 클래스
 *
 * <pre>
 * 2009.04.01 박정규 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통서비스 개발팀 박정규
 * @since 2009.04.01
 */
public interface EgovFaqManageService {

    /**
	 * FAQ 글을 조회한다.
	 * @return 조회한 글
	 */
	FaqManageVO selectFaqListDetail(FaqManageVO vo);

	/**
	 * 조회수를 수정한다.
	 */
    void updateFaqInqireCo(FaqManageVO vo);


    /**
	 * FAQ 글 목록을 조회한다.
	 * @return 글 목록
	 */
	List<?> selectFaqList(FaqManageDefaultVO searchVO);

    /**
	 * FAQ 글 총 갯수를 조회한다.
	 * @return 글 총 갯수
	 */
    int selectFaqListTotCnt(FaqManageDefaultVO searchVO);

	/**
	 * FAQ글ㅇ르 등록한다.
	 */
    void insertFaqCn(FaqManageVO vo);


	/**
	 * FAQ 글을 수정한다.
	 */
    void updateFaqCn(FaqManageVO vo);

	/**
	 * FAQ 글을 삭제한다.
	 */
    void deleteFaqCn(FaqManageVO vo);


}
