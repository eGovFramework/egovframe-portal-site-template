package egovframework.let.sym.ccm.zip.service;

import java.io.InputStream;
import java.util.List;

/**
 * 우편번호에 관한 서비스 인터페이스 클래스를 정의한다
 *
 * <pre>
 * 2009.04.01 이중호 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통서비스 개발팀 이중호
 * @since 2009.04.01
 */
public interface EgovCcmZipManageService {

	/**
	 * 우편번호를 삭제한다.
	 */
	void deleteZip(Zip zip);

	/**
	 * 우편번호 전체를 삭제한다.
	 */
	void deleteAllZip();

	/**
	 * 우편번호를 등록한다.
	 */
	void insertZip(Zip zip);

	/**
	 * 우편번호 엑셀파일을 등록한다.
	 */
	void insertExcelZip(InputStream file);

	/**
	 * 우편번호 상세항목을 조회한다.
	 * @return Zip(우편번호)
	 */
	Zip selectZipDetail(Zip zip);

	/**
	 * 우편번호 목록을 조회한다.
	 * @return List(우편번호 목록)
	 */
	List<?> selectZipList(ZipVO searchVO);

    /**
	 * 우편번호 총 갯수를 조회한다.
     * @return int(우편번호 총 갯수)
     */
    int selectZipListTotCnt(ZipVO searchVO);

	/**
	 * 우편번호를 수정한다.
	 */
	void updateZip(Zip zip);

}
