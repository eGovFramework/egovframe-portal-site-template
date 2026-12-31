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
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovQnaAnswerSearchTest.class)
@ComponentScan(basePackageClasses = QnaManageDAO.class)
@Sql(statements = {
	"INSERT INTO LETTNQAINFO (QA_ID, WRTER_NM, QNA_PROCESS_STTUS_CODE) VALUES ('QA_TEST_1', '이용자', '1')",
	"INSERT INTO LETTNQAINFO (QA_ID, WRTER_NM, QNA_PROCESS_STTUS_CODE) VALUES ('QA_TEST_2', '이용자', '2')",
	"INSERT INTO LETTNQAINFO (QA_ID, WRTER_NM, QNA_PROCESS_STTUS_CODE) VALUES ('QA_TEST_3', '담당자', '3')"
})
class EgovQnaAnswerSearchTest extends EgovTestAbstractSpring {

	@Autowired
	private EgovQnaManageService service;

	private QnaManageDefaultVO search(String condition, String keyword) {
		QnaManageDefaultVO query = new QnaManageDefaultVO();
		query.setSearchCondition(condition);
		query.setSearchKeyword(keyword);
		query.setFirstIndex(0);
		return query;
	}

	private String onlyQuestionId(List<?> page) {
		assertEquals(1, page.size());
		return ((Map<?, ?>) page.get(0)).get("qaId").toString().trim();
	}

	@Test
	void returnsRemainingQuestionOnLastPage() {
		QnaManageDefaultVO query = search("wrterNm", "이용자");
		query.setRecordCountPerPage(1);
		assertEquals("QA_TEST_2", onlyQuestionId(service.selectQnaList(query)));
		query.setFirstIndex(1);
		assertEquals("QA_TEST_1", onlyQuestionId(service.selectQnaList(query)));
		query.setFirstIndex(2);
		assertEquals(0, service.selectQnaList(query).size());
	}

	@Test
	void countsMatchingStatusesAcrossPages() {
		QnaManageDefaultVO query = search("qnaProcessSttusCodeNm", "접수");
		query.setRecordCountPerPage(1);
		assertEquals(2, service.selectQnaAnswerListTotCnt(query));
		assertEquals("QA_TEST_2", onlyQuestionId(service.selectQnaAnswerList(query)));
		query.setFirstIndex(1);
		assertEquals("QA_TEST_1", onlyQuestionId(service.selectQnaAnswerList(query)));
		query.setFirstIndex(2);
		assertEquals(0, service.selectQnaAnswerList(query).size());
	}

	@Test
	void excludesOtherStatusesAndEmptyMatches() {
		QnaManageDefaultVO query = search("qnaProcessSttusCodeNm", "완료");
		assertEquals(1, service.selectQnaAnswerListTotCnt(query));
		assertEquals(1, service.selectQnaAnswerList(query).size());
		query.setSearchKeyword("없는 상태");
		assertEquals(0, service.selectQnaAnswerListTotCnt(query));
		assertEquals(0, service.selectQnaAnswerList(query).size());
	}

	@Test
	void countsWriterMatchesRegardlessOfStatus() {
		QnaManageDefaultVO query = search("wrterNm", "이용자");
		assertEquals(2, service.selectQnaAnswerListTotCnt(query));
		assertEquals(2, service.selectQnaAnswerList(query).size());
	}
}
