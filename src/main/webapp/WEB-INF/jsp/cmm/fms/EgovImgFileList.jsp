<%-- EgovImgFileList.jsp : 이미지 파일 조회화면(include) (2009.03.31 이삼섭) --%>
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" uri="http://egovframework.gov/ctl/ui"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<table style="display: inline;">
	<c:forEach var="fileVO" items="${fileList}" varStatus="status">
		<tr>
			<td></td>
		</tr>
		<tr>
			<td>
				<img src='<c:url value='/cmm/fms/getImage.do'/>?atchFileId=<c:out value="${fileVO.atchFileId}"/>&fileSn=<c:out value="${fileVO.fileSn}"/>' alt="파일보기링크" />
			</td>
		</tr>
		<tr>
			<td></td>
		</tr>
	</c:forEach>
</table>