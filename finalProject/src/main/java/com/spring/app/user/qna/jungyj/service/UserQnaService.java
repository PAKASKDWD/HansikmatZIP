<<<<<<< HEAD
<<<<<<< HEAD
package com.spring.app.user.qna.jungyj.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.spring.app.qna.jungyj.domain.QnaDTO;

public interface UserQnaService {

	// 사용자 문의사항 등록
	void qnaRegister(QnaDTO qnaDto, List<MultipartFile> files) throws Exception;

	// 사용자 문의사항 조회(페이징 처리)
	Map<String, Object> getPageQna(int userseq, int currentShowPageNo, int sizePerPage);

}
=======
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
package com.spring.app.user.qna.jungyj.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.spring.app.qna.jungyj.domain.QnaDTO;

public interface UserQnaService {

	// 사용자 문의사항 등록
	void qnaRegister(QnaDTO qnaDto, List<MultipartFile> files) throws Exception;

	// 사용자 문의사항 조회(페이징 처리)
	Map<String, Object> getPageQna(int userseq, int currentShowPageNo, int sizePerPage);

}
<<<<<<< HEAD
>>>>>>> fc0a8a4 (finalproject First commit)
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
