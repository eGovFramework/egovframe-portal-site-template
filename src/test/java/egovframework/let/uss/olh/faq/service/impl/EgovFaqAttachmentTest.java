package egovframework.let.uss.olh.faq.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import egovframework.let.uss.olh.faq.service.EgovFaqManageService;
import egovframework.let.uss.olh.faq.service.FaqManageVO;
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovFaqAttachmentTest.class)
@ComponentScan(basePackageClasses = FaqManageDAO.class)
class EgovFaqAttachmentTest extends EgovTestAbstractSpring {

	@Autowired
	private EgovFaqManageService service;

	private FaqManageVO register(String attachmentId) {
		FaqManageVO faq = new FaqManageVO();
		faq.setQestnSj("이용 안내");
		faq.setQestnCn("몇 시에 여나요?");
		faq.setAnswerCn("오전 9시입니다.");
		faq.setFrstRegisterId("USRCNFRM_00000000000");
		faq.setLastUpdusrId(faq.getFrstRegisterId());
		faq.setAtchFileId(attachmentId);
		service.insertFaqCn(faq);
		return service.selectFaqListDetail(faq);
	}

	@Test
	void registersWithoutAttachment() {
		FaqManageVO saved = register("");
		assertEquals("이용 안내", saved.getQestnSj());
		assertNull(saved.getAtchFileId());
	}

	@Test
	void editsAnswerWithoutAttachment() {
		FaqManageVO faq = register(null);
		faq.setAtchFileId("");
		faq.setAnswerCn("오전 10시입니다.");
		service.updateFaqCn(faq);
		FaqManageVO saved = service.selectFaqListDetail(faq);
		assertEquals("오전 10시입니다.", saved.getAnswerCn());
		assertNull(saved.getAtchFileId());
	}

	@Test
	@Sql(statements = "INSERT INTO LETTNFILE (ATCH_FILE_ID, CREAT_DT, USE_AT) VALUES ('FILE_000000000000FAQ', CURRENT_TIMESTAMP, 'Y')")
	void retainsExistingAttachment() {
		String fileId = "FILE_000000000000FAQ";
		FaqManageVO faq = register(fileId);
		assertEquals(fileId, faq.getAtchFileId());
		faq.setAnswerCn("오전 10시입니다.");
		service.updateFaqCn(faq);
		assertEquals(fileId, service.selectFaqListDetail(faq).getAtchFileId());
	}
}
