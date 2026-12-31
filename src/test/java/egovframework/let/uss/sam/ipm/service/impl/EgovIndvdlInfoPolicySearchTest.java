package egovframework.let.uss.sam.ipm.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import egovframework.com.cmm.ComDefaultVO;
import egovframework.let.uss.sam.ipm.service.EgovIndvdlInfoPolicyService;
import egovframework.test.EgovTestAbstractSpring;

@ContextConfiguration(classes = EgovIndvdlInfoPolicySearchTest.class)
@ComponentScan(basePackageClasses = IndvdlInfoPolicyDao.class)
@Sql(statements = {
	"INSERT INTO LETTNINDVDLINFOPOLICY (INDVDL_INFO_POLICY_ID, INDVDL_INFO_POLICY_NM, INDVDL_INFO_POLICY_CN) VALUES ('IPM_TEST_1', '열람실정책 A', '예약 안내')",
	"INSERT INTO LETTNINDVDLINFOPOLICY (INDVDL_INFO_POLICY_ID, INDVDL_INFO_POLICY_NM, INDVDL_INFO_POLICY_CN) VALUES ('IPM_TEST_2', '열람실정책 B', '방문 안내')",
	"INSERT INTO LETTNINDVDLINFOPOLICY (INDVDL_INFO_POLICY_ID, INDVDL_INFO_POLICY_NM, INDVDL_INFO_POLICY_CN) VALUES ('IPM_TEST_3', '회원정책', '열람실정책 참조')"
})
class EgovIndvdlInfoPolicySearchTest extends EgovTestAbstractSpring {

	@Autowired
	private EgovIndvdlInfoPolicyService service;

	@Test
	void countsAllNameMatchesAcrossPages() {
		ComDefaultVO query = new ComDefaultVO();
		query.setSearchCondition("INDVDL_INFO_POLICY_NM");
		query.setSearchKeyword("열람실정책");
		query.setRecordCountPerPage(1);
		query.setFirstIndex(1);
		assertEquals(1, service.selectIndvdlInfoPolicyList(query).size());
		assertEquals(2, service.selectIndvdlInfoPolicyListCnt(query));
	}

	@Test
	void countsDescriptionMatchesIndependentlyOfNames() {
		ComDefaultVO query = new ComDefaultVO();
		query.setSearchCondition("INDVDL_INFO_POLICY_CN");
		query.setSearchKeyword("열람실정책");
		query.setFirstIndex(0);
		assertEquals(1, service.selectIndvdlInfoPolicyList(query).size());
		assertEquals(1, service.selectIndvdlInfoPolicyListCnt(query));
		query.setSearchKeyword("일치하는정책없음");
		assertEquals(0, service.selectIndvdlInfoPolicyList(query).size());
		assertEquals(0, service.selectIndvdlInfoPolicyListCnt(query));
	}
}
