package egovframework.let.uss.olh.qna.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import egovframework.let.uss.olh.qna.service.EgovQnaManageService;
import egovframework.let.uss.olh.qna.service.QnaManageDefaultVO;
import egovframework.let.uss.olh.qna.service.QnaManageVO;
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovQnaViewCountTest.class)
@ComponentScan(basePackageClasses = QnaManageDAO.class)
class EgovQnaViewCountTest extends EgovTestAbstractSpring {

	@Autowired
	private EgovQnaManageService service;

	@Test
	@Sql(statements = "INSERT INTO LETTNQAINFO (QA_ID, WRTER_NM, QNA_PROCESS_STTUS_CODE, RDCNT) "
		+ "VALUES ('QA_TEST_VIEW_COUNT', '조회수테스트', '1', 0)")
	void showsSameCountInBothListsBeforeAndAfterOpeningQuestion() {
		QnaManageDefaultVO query = new QnaManageDefaultVO();
		query.setSearchCondition("wrterNm");
		query.setSearchKeyword("조회수테스트");
		query.setFirstIndex(0);
		assertCount(0, service.selectQnaList(query));
		assertCount(0, service.selectQnaAnswerList(query));

		QnaManageVO question = new QnaManageVO();
		question.setQaId("QA_TEST_VIEW_COUNT");
		service.updateQnaInqireCo(question);
		assertCount(1, service.selectQnaList(query));
		assertCount(1, service.selectQnaAnswerList(query));
		assertEquals("1", service.selectQnaListDetail(question).getInqireCo());
	}

	private void assertCount(int expected, List<?> rows) {
		assertEquals(1, rows.size());
		Map<?, ?> row = (Map<?, ?>) rows.get(0);
		assertEquals(String.valueOf(expected), String.valueOf(row.get("rdcnt")));
	}
}
