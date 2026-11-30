package egovframework.let.sec.gmt.service;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * 그룹관리에 대한 Vo 클래스를 정의한다.
 *
 * <pre>
 * 2009.03.20 이문준 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통서비스 개발팀 이문준
 * @since 2009.06.01
 */
@Getter
@Setter
public class GroupManageVO extends GroupManage {

	/**
	 * serialVersionUID
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 그룹 목록
	 */
	List<GroupManageVO> groupManageList;
	/**
	 * 삭제대상 목록
	 */
	String[] delYn;

}