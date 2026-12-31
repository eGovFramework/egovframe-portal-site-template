package egovframework.let.uss.olh.qna.web;

import java.beans.PropertyEditorSupport;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

@ControllerAdvice(assignableTypes = { EgovQnaManageController.class, EgovQnaAdminManageController.class })
class QnaAnswerBinder {

	@InitBinder("qnaManageVO")
	void bindAnswer(WebDataBinder binder) {
		// 답변은 앞뒤 공백을 보존하고, 전송 시 CRLF가 된 줄바꿈은 입력 칸과 같이 한 글자로 셉니다.
		binder.registerCustomEditor(String.class, "answerCn", new PropertyEditorSupport() {
			@Override
			public void setAsText(String text) {
				setValue(text.replace("\r\n", "\n"));
			}
		});
	}
}
