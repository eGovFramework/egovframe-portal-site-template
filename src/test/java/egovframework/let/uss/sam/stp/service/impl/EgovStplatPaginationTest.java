package egovframework.let.uss.sam.stp.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import egovframework.let.uss.sam.stp.service.EgovStplatManageService;
import egovframework.let.uss.sam.stp.service.StplatManageDefaultVO;
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovStplatPaginationTest.class)
@ComponentScan(basePackageClasses = StplatManageDAO.class)
@Sql(statements = {
	"INSERT INTO LETTNSTPLATINFO (USE_STPLAT_ID, USE_STPLAT_NM, USE_STPLAT_CN) VALUES ('STP_TEST_1', '열람실약관 A', '방문 안내')",
	"INSERT INTO LETTNSTPLATINFO (USE_STPLAT_ID, USE_STPLAT_NM, USE_STPLAT_CN) VALUES ('STP_TEST_2', '열람실약관 B', '가입 안내')",
	"INSERT INTO LETTNSTPLATINFO (USE_STPLAT_ID, USE_STPLAT_NM, USE_STPLAT_CN) VALUES ('STP_TEST_3', '회원약관', '열람실약관 참조')"
})
class EgovStplatPaginationTest extends EgovTestAbstractSpring {

	@Autowired
	private EgovStplatManageService service;

	private StplatManageDefaultVO search(String condition) {
		StplatManageDefaultVO query = new StplatManageDefaultVO();
		query.setSearchCondition(condition);
		query.setSearchKeyword("열람실약관");
		query.setFirstIndex(0);
		return query;
	}

	@Test
	void countsOnlyMatchingNames() {
		StplatManageDefaultVO query = search("useStplatNm");
		assertEquals(2, service.selectStplatListTotCnt(query));
		assertEquals(2, service.selectStplatList(query).size());
	}

	@Test
	void countsContentMatchesSeparatelyFromNames() {
		StplatManageDefaultVO query = search("useStplatCn");
		assertEquals(1, service.selectStplatListTotCnt(query));
		assertEquals(1, service.selectStplatList(query).size());
		query.setSearchKeyword("해당약관없음");
		assertEquals(0, service.selectStplatListTotCnt(query));
		assertEquals(0, service.selectStplatList(query).size());
	}

	@Test
	void returnsRemainingTermOnSecondPage() {
		StplatManageDefaultVO query = search("useStplatNm");
		query.setRecordCountPerPage(1);
		query.setFirstIndex(1);
		assertEquals(1, service.selectStplatList(query).size());
		query.setFirstIndex(2);
		assertEquals(0, service.selectStplatList(query).size());
	}
}
