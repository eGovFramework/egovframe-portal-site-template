package egovframework.com.sec.security;

import org.egovframe.rte.fdl.security.userdetails.util.EgovUserDetailsHelper;
import org.springframework.stereotype.Component;

import egovframework.com.cmm.LoginVO;
import egovframework.let.cop.bbs.service.impl.BBSManageDAO;
import javax.annotation.Resource;

/**
 * 첨부파일 업무 객체 접근 권한 검증
 */
@Component("egovFileAuth")
public class EgovFileAuthorizer {

	@Resource(name = "BBSManageDAO")
	private BBSManageDAO bbsManageDAO;

	public boolean isAdmin() {
		return EgovUserDetailsHelper.getAuthorities() != null
				&& EgovUserDetailsHelper.getAuthorities().contains("ROLE_ADMIN");
	}

	public boolean isAuthenticated() {
		return EgovUserDetailsHelper.isAuthenticated();
	}

	/**
	 * 첨부파일 삭제 권한. 관리자 또는 사용 중인 본인 게시물의 첨부파일만 삭제할 수 있다.
	 */
	public boolean canDelete(String atchFileId) {
		if (!isAuthenticated()) {
			return false;
		}
		if (isAdmin()) {
			return true;
		}
		LoginVO user = (LoginVO) EgovUserDetailsHelper.getAuthenticatedUser();
		if (user == null || user.getUniqId() == null) {
			return false;
		}
		return bbsManageDAO.countArticleByAtchFileIdAndOwner(atchFileId, user.getUniqId()) > 0;
	}

	/**
	 * 첨부파일 조회(다운로드·미리보기) 권한. 관리자 또는 사용 중인 본인 게시물의 첨부파일만 조회할 수 있다.
	 * 게시물에 연결되지 않은(삭제된 게시물 포함) 첨부파일은 허용하지 않는다.
	 */
	public boolean canAccess(String atchFileId) {
		if (!isAuthenticated()) {
			return false;
		}
		if (isAdmin()) {
			return true;
		}
		LoginVO user = (LoginVO) EgovUserDetailsHelper.getAuthenticatedUser();
		if (user == null || user.getUniqId() == null) {
			return false;
		}
		return bbsManageDAO.countArticleByAtchFileIdAndOwner(atchFileId, user.getUniqId()) > 0;
	}
}
