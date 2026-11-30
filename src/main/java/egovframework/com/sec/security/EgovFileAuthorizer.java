package egovframework.com.sec.security;

import org.egovframe.rte.fdl.security.userdetails.util.EgovUserDetailsHelper;
import org.springframework.stereotype.Component;

import egovframework.com.cmm.LoginVO;
import egovframework.let.cop.bbs.service.impl.BBSManageDAO;
import egovframework.let.uss.olh.faq.service.impl.FaqManageDAO;
import jakarta.annotation.Resource;

/**
 * 첨부파일 업무 객체 접근 권한 검증
 */
@Component("egovFileAuth")
public class EgovFileAuthorizer {

	@Resource(name = "BBSManageDAO")
	private BBSManageDAO bbsManageDAO;

	@Resource(name = "FaqManageDAO")
	private FaqManageDAO faqManageDAO;

	public boolean isAdmin() {
		return EgovUserDetailsHelper.getAuthorities() != null
				&& EgovUserDetailsHelper.getAuthorities().contains("ROLE_ADMIN");
	}

	public boolean isAuthenticated() {
		return EgovUserDetailsHelper.isAuthenticated();
	}

	/**
	 * 첨부파일 삭제 권한. 관리자 또는 본인 게시물의 첨부파일만 삭제할 수 있으며,
	 * 어떤 게시물에도 연결되지 않은 첨부파일은 (조회와 달리) 삭제할 수 없다.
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
		int bbsOwnerCount = bbsManageDAO.countArticleByAtchFileIdAndOwner(atchFileId, user.getUniqId());
		if (bbsOwnerCount > 0) {
			return true;
		}
		int faqLinkedCount = faqManageDAO.countFaqByAtchFileId(atchFileId);
		if (faqLinkedCount > 0) {
			return false;
		}
		int bbsLinkedCount = bbsManageDAO.countArticleByAtchFileId(atchFileId);
		return bbsLinkedCount == 0;
	}
}
