package egovframework.let.cop.com.service.impl;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.EgovAbstractMapper;
import org.springframework.stereotype.Repository;

import egovframework.let.cop.com.service.BoardUseInf;
import egovframework.let.cop.com.service.BoardUseInfVO;

/**
 * 게시판 이용정보를 관리하기 위한 데이터 접근 클래스
 *
 * <pre>
 * 2009.04.02 이삼섭 최초 생성
 * 2011.05.31 JJY 경량환경 커스터마이징버전 생성
 * 2026.06.20 이백행 [2026년 컨트리뷰션] 불필요한 예외 제거
 * </pre>
 *
 * @author 공통서비스개발팀 이삼섭
 * @since 2009.04.02
 */
@Repository("BBSUseInfoManageDAO")
public class BBSUseInfoManageDAO extends EgovAbstractMapper {

    /**
     * 게시판 사용 정보를 삭제한다.
     */
    public void deleteBBSUseInf(BoardUseInf bdUseInf) {
    	update("BBSUseInfoManageDAO.deleteBBSUseInf", bdUseInf);
    }

    /**
     * 커뮤니티에 사용되는 게시판 사용정보 목록을 조회한다.
     */
    public List<BoardUseInf> selectBBSUseInfByCmmnty(BoardUseInfVO bdUseVO) {
    	return selectList("BBSUseInfoManageDAO.selectBBSUseInfByCmmnty", bdUseVO);
    }

    /**
     * 동호회에 사용되는 게시판 사용정보 목록을 조회한다.
     */
    public List<BoardUseInf> selectBBSUseInfByClub(BoardUseInfVO bdUseVO) {
    	return selectList("BBSUseInfoManageDAO.selectBBSUseInfByClub", bdUseVO);
    }

    /**
     * 커뮤니티에 사용되는 모든 게시판 사용정보를 삭제한다.
     */
    public void deleteAllBBSUseInfByCmmnty(BoardUseInfVO bdUseVO) {
    	update("BBSUseInfoManageDAO.deleteAllBBSUseInfByCmmnty", bdUseVO);
    }

    /**
     * 동호회에 사용되는 모든 게시판 사용정보를 삭제한다.
     */
    public void deleteAllBBSUseInfByClub(BoardUseInfVO bdUseVO) {
    	update("BBSUseInfoManageDAO.deleteAllBBSUseInfByClub", bdUseVO);
    }

    /**
     * 게시판 사용정보를 등록한다.
     */
    public void insertBBSUseInf(BoardUseInf bdUseInf) {
    	insert("BBSUseInfoManageDAO.insertBBSUseInf", bdUseInf);
    }

    /**
     * 게시판 사용정보 목록을 조회한다.
     */
    public List<BoardUseInfVO> selectBBSUseInfs(BoardUseInfVO bdUseVO) {
    	return selectList("BBSUseInfoManageDAO.selectBBSUseInfs", bdUseVO);
    }

    public int selectBBSUseInfsCnt(BoardUseInfVO bdUseVO) {
    	return (Integer)selectOne("BBSUseInfoManageDAO.selectBBSUseInfsCnt", bdUseVO);
    }

    /**
     * 게시판 사용정보에 대한 상세정보를 조회한다.
     */
    public BoardUseInfVO selectBBSUseInf(BoardUseInfVO bdUseVO) {
    	return (BoardUseInfVO)selectOne("BBSUseInfoManageDAO.selectBBSUseInf", bdUseVO);
    }

    /**
     * 게시판 사용정보를 수정한다.
     */
    public void updateBBSUseInf(BoardUseInf bdUseInf) {
    	update("BBSUseInfoManageDAO.updateBBSUseInf", bdUseInf);
    }

    /**
     * 게시판에 대한 사용정보를 삭제한다.
     */
    public void deleteBBSUseInfByBoardId(BoardUseInf bdUseInf) {
    	update("BBSUseInfoManageDAO.deleteBBSUseInfByBoardId", bdUseInf);
    }

    /**
     * 커뮤니티, 동호회에 사용되는 게시판 사용정보에 대한 목록을 조회한다.
     */
    public List<BoardUseInfVO> selectBBSUseInfsByTrget(BoardUseInfVO bdUseVO) {
    	return selectList("BBSUseInfoManageDAO.selectBBSUseInfsByTrget", bdUseVO);
    }

    /**
     * 커뮤니티, 동호회에 사용되는 게시판 사용정보에 대한 전체 건수를 조회한다.
     */
    public int selectBBSUseInfsCntByTrget(BoardUseInfVO bdUseVO) {
    	return (Integer)selectOne("BBSUseInfoManageDAO.selectBBSUseInfsCntByTrget", bdUseVO);
    }

    /**
     * 커뮤니티, 동호회에 사용되는 게시판 사용정보를 수정한다.
     */
    public void updateBBSUseInfByTrget(BoardUseInf bdUseInf) {
    	update("BBSUseInfoManageDAO.updateBBSUseInfByTrget", bdUseInf);
    }
}
