package egovframework.let.cop.bbs.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import egovframework.com.cmm.service.EgovFileMngService;
import egovframework.com.cmm.service.FileVO;
import egovframework.let.cop.bbs.service.Board;
import egovframework.let.cop.bbs.service.BoardVO;

/**
 * 게시물 삭제 시 첨부파일 정리 대상이 요청 값이 아니라 저장된 게시물의 첨부파일인지 확인한다.
 *
 * <p>요청 값을 쓰면 삭제된 게시물의 첨부가 사용 중 상태로 남거나(KVE-2026-3321 [2]의 전제),
 * 다른 게시물의 첨부가 사용중지될 수 있다. DB 없이 DAO·파일 서비스를 대역으로 바꿔 검증한다.</p>
 */
@DisplayName("게시물 삭제 시 첨부파일 정리")
class EgovBBSManageServiceImplDeleteBoardArticleTest {

	private static final String BBS_ID = "BBSMSTR_AAAAAAAAAAAA";
	private static final long NTT_ID = 7L;
	private static final String STORED_FILE_ID = "FILE_000000000000001";
	private static final String OTHER_FILE_ID = "FILE_000000000000002";

	private final List<String> cleanedFileIds = new ArrayList<>();
	private final List<Board> deletedArticles = new ArrayList<>();
	private final List<String> lookedUpKeys = new ArrayList<>();
	private BoardVO storedArticle;
	private EgovBBSManageServiceImpl service;

	@BeforeEach
	void setUp() {
		SecurityContextHolder.clearContext();

		BBSManageDAO dao = new BBSManageDAO() {
			@Override
			public BoardVO selectBoardArticle(BoardVO boardVO) {
				lookedUpKeys.add(boardVO.getBbsId() + "/" + boardVO.getNttId());
				return storedArticle;
			}

			@Override
			public void deleteBoardArticle(Board board) {
				deletedArticles.add(board);
			}
		};
		EgovFileMngService fileService = (EgovFileMngService) Proxy.newProxyInstance(
				getClass().getClassLoader(), new Class<?>[] { EgovFileMngService.class }, (proxy, method, args) -> {
					if ("deleteAllFileInf".equals(method.getName())) {
						cleanedFileIds.add(((FileVO) args[0]).getAtchFileId());
						return null;
					}
					throw new UnsupportedOperationException(method.getName());
				});

		service = new EgovBBSManageServiceImpl();
		ReflectionTestUtils.setField(service, "bbsMngDAO", dao);
		ReflectionTestUtils.setField(service, "fileService", fileService);
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("요청에 첨부파일 ID가 없어도 저장된 게시물의 첨부파일을 정리한다")
	void cleansStoredAttachmentWhenRequestOmitsIt() {
		storedArticle = stored(STORED_FILE_ID);

		service.deleteBoardArticle(request(null));

		assertEquals(Collections.singletonList(STORED_FILE_ID), cleanedFileIds);
		assertEquals(1, deletedArticles.size());
		assertEquals(Collections.singletonList(BBS_ID + "/" + NTT_ID), lookedUpKeys);
	}

	@Test
	@DisplayName("요청에 다른 게시물의 첨부파일 ID를 넣어도 저장된 게시물의 첨부파일만 정리한다")
	void ignoresAttachmentIdFromRequest() {
		storedArticle = stored(STORED_FILE_ID);

		service.deleteBoardArticle(request(OTHER_FILE_ID));

		assertEquals(Collections.singletonList(STORED_FILE_ID), cleanedFileIds);
	}

	@Test
	@DisplayName("첨부파일이 없는 게시물은 요청에 첨부파일 ID가 있어도 아무 첨부도 정리하지 않는다")
	void cleansNothingWhenStoredArticleHasNoAttachment() {
		storedArticle = stored(null);
		service.deleteBoardArticle(request(OTHER_FILE_ID));

		storedArticle = stored("   ");
		service.deleteBoardArticle(request(OTHER_FILE_ID));

		assertTrue(cleanedFileIds.isEmpty(), "정리된 첨부: " + cleanedFileIds);
		assertEquals(2, deletedArticles.size());
	}

	@Test
	@DisplayName("저장된 게시물을 찾지 못하면 아무 첨부도 정리하지 않는다")
	void cleansNothingWhenArticleNotFound() {
		storedArticle = null;

		service.deleteBoardArticle(request(OTHER_FILE_ID));

		assertTrue(cleanedFileIds.isEmpty(), "정리된 첨부: " + cleanedFileIds);
	}

	private static Board request(String atchFileId) {
		Board board = new Board();
		board.setBbsId(BBS_ID);
		board.setNttId(NTT_ID);
		board.setAtchFileId(atchFileId);
		return board;
	}

	private static BoardVO stored(String atchFileId) {
		BoardVO vo = new BoardVO();
		vo.setBbsId(BBS_ID);
		vo.setNttId(NTT_ID);
		vo.setAtchFileId(atchFileId);
		return vo;
	}
}
