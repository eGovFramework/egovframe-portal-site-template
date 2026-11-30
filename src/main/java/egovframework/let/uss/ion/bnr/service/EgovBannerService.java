package egovframework.let.uss.ion.bnr.service;

import java.util.List;
/**
 * 배너에 대한 Service Interface를 정의한다.
 * 배너에 대한 등록, 수정, 삭제, 조회, 반영확인 기능을 제공한다.
 * 배너의 조회기능은 목록조회, 상세조회로 구분된다.
 *
 * <pre>
 * 2009.08.03 lee.m.j 최초 생성
 * 2011.08.31 JJY 경량환경 템플릿 커스터마이징버전 생성
 * </pre>
 *
 * @author 공통서비스개발팀 lee.m.j
 * @since 2009.08.03
 */
public interface EgovBannerService {

	/**
	 * 배너를 관리하기 위해 등록된 배너목록을 조회한다.
	 * @param bannerVO - 배너 Vo
	 * @return List - 배너 목록
	 */
	public List<BannerVO> selectBannerList(BannerVO bannerVO);

	/**
	 * 배너목록 총 갯수를 조회한다.
	 * @param bannerVO - 배너 Vo
	 * @return int - 배너 카운트 수
	 */
	public int selectBannerListTotCnt(BannerVO bannerVO);
	
	/**
	 * 등록된 배너의 상세정보를 조회한다.
	 * @param bannerVO - 배너 Vo
	 * @return BannerVO - 배너 Vo
	 */
	public BannerVO selectBanner(BannerVO bannerVO);

	/**
	 * 배너정보를 신규로 등록한다.
	 * @param banner - 배너 model
	 */
	public BannerVO insertBanner(Banner banner, BannerVO bannerVO);

	/**
	 * 기 등록된 배너정보를 수정한다.
	 * @param banner - 배너 model
	 */
	public void updateBanner(Banner banner);

	/**
	 * 기 등록된 배너정보를 삭제한다.
	 * @param banner - 배너 model
	 */
	public void deleteBanner(Banner banner);

	/**
	 * 기 등록된 배너정보의 이미지파일을 삭제한다.
	 * @param banner - 배너 model
	 */
	public void deleteBannerFile(Banner banner);

	/**
	 * 배너가 특정화면에 반영된 결과를 조회한다.
	 * @param bannerVO - 배너 Vo
	 * @return BannerVO - 배너 Vo
	 */
	public List<BannerVO> selectBannerResult(BannerVO bannerVO);
}
