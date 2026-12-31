package egovframework.let.uss.olh.faq.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import egovframework.let.uss.olh.faq.service.EgovFaqManageService;
import egovframework.let.uss.olh.faq.service.FaqManageDefaultVO;
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovFaqPaginationTest.class)
@ComponentScan(basePackageClasses = FaqManageDAO.class)
class EgovFaqPaginationTest extends EgovTestAbstractSpring {

	private static final String INSERT = "INSERT INTO LETTNFAQINFO (FAQ_ID, QESTN_SJ, FRST_REGIST_PNTTM, "
		+ "FRST_REGISTER_ID, LAST_UPDT_PNTTM, LAST_UPDUSR_ID) VALUES (";
	private static final String AUDIT = ", CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM')";

	@Autowired
	private EgovFaqManageService service;

	@Test
	@Sql(statements = {
		INSERT + "'FAQ_PAGE_1', '자료실이용안내 1'" + AUDIT,
		INSERT + "'FAQ_PAGE_2', '자료실이용안내 2'" + AUDIT,
		INSERT + "'FAQ_PAGE_3', '다른 제목'" + AUDIT,
		INSERT + "'FAQ_PAGE_4', '자료실이용안내 4'" + AUDIT
	})
	void paginatesMatchingTitlesInDescendingOrder() {
		FaqManageDefaultVO query = new FaqManageDefaultVO();
		query.setSearchCondition("qestnSj");
		query.setSearchKeyword("자료실이용안내");
		query.setRecordCountPerPage(2);

		assertEquals(3, service.selectFaqListTotCnt(query));
		assertEquals(List.of("자료실이용안내 4", "자료실이용안내 2"), titles(query, 0));
		assertEquals(List.of("자료실이용안내 1"), titles(query, 2));
		assertEquals(List.of(), titles(query, 4));
	}

	private List<?> titles(FaqManageDefaultVO query, int offset) {
		query.setFirstIndex(offset);
		return service.selectFaqList(query).stream()
			.map(row -> ((Map<?, ?>) row).get("qestnSj"))
			.toList();
	}
}
