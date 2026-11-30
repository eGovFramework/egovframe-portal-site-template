package egovframework.let.cop.bbs.service;

import java.util.Map;

/**
 * 게시판 속성관리를 위한 서비스 인터페이스 클래스
 *
 * <pre>
 * 2009.08.25 한성곤 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통 서비스 개발팀 한성곤
 * @since 2009.08.25
 */
public interface EgovBBSLoneMasterService {

	/**
	 * 등록된 게시판 속성정보를 삭제한다.
	 */
	public void deleteMaster(BoardMaster boardMaster);

	/**
	 * 신규 게시판 속성정보를 생성한다.
	 */
	public String insertMaster(BoardMaster boardMaster);

	/**
	 * 게시판 속성정보 한 건을 상세조회한다.
	 */
	public BoardMasterVO selectMaster(BoardMaster searchVO);

	/**
	 * 게시판 속성 정보의 목록을 조회 한다.
	 */
	public Map<String, Object> selectMasterList(BoardMasterVO searchVO);

	/**
	 * 게시판 속성정보를 수정한다.
	 */
	public void updateMaster(BoardMaster boardMaster);

}