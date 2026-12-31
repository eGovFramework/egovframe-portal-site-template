package egovframework.let.uss.olh.qna.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import egovframework.let.uss.olh.qna.service.EgovQnaManageService;
import egovframework.let.uss.olh.qna.service.QnaManageVO;
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovQnaAnswerEditTest.class)
@ComponentScan(basePackageClasses = QnaManageDAO.class)
@Sql(statements = "INSERT INTO LETTNQAINFO (QA_ID, QNA_PROCESS_STTUS_CODE) VALUES ('QA_EDIT_TEST', '1')")
class EgovQnaAnswerEditTest extends EgovTestAbstractSpring {

	@Autowired
	private EgovQnaManageService service;

	private QnaManageVO save(String answer, String status) {
		QnaManageVO vo = new QnaManageVO();
		vo.setQaId("QA_EDIT_TEST");
		vo.setAnswerCn(answer);
		vo.setQnaProcessSttusCode(status);
		service.updateQnaCnAnswer(vo);
		return service.selectQnaListDetail(vo);
	}

	@Test
	void keepsOriginalLineEndingsWhenOnlyStatusChanges() {
		String original = "\r\n  도서관 이용 안내\r\n평일 9시부터입니다.  \r\n";
		save(original, "2");
		QnaManageVO result = save(original.replace("\r\n", "\n"), "3");

		assertEquals("3", result.getQnaProcessSttusCode());
		assertEquals(original, result.getAnswerCn());
	}

	@Test
	void savesIntentionalWhitespaceEdits() {
		save("  이용 시간\r\n  오전 9시입니다.  ", "2");
		String revised = "이용 시간\n\n  오전 9시입니다.";

		assertEquals(revised, save(revised, "3").getAnswerCn());
	}
}
