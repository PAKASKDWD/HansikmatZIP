<<<<<<< HEAD
<<<<<<< HEAD
package com.spring.app.user.qna.jungyj.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.domain.Page;

import com.spring.app.qna.jungyj.domain.QnaDTO;
import com.spring.app.qna.jungyj.domain.QnaImagesDTO;

@Mapper
public interface UserQnaDAO {

	void insertQna(QnaDTO qnaDto);

	void insertQnaImage(QnaImagesDTO imgDto);
	
	List<String> findAllUsedQnaImageFilenames();

//	int qnaTotalCount(int userseq);

	// 사용자 qna 목록 조회(페이징 처리)
//	List<QnaDTO> qnaSelectAll(Map<String, Integer> paraMap);

	// 사용자 qna 목록 조회(페이징 처리)
	int getTotalCount(Map<String, Object> paraMap);

	// qna 총 개수
	List<QnaDTO> getPageQna(Map<String, Object> paraMap);

	// 각 문의글 별로 이미지 파일명 조회
	List<String> getQnaImages(Integer qnaseq);

}
=======
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
package com.spring.app.user.qna.jungyj.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.domain.Page;

import com.spring.app.qna.jungyj.domain.QnaDTO;
import com.spring.app.qna.jungyj.domain.QnaImagesDTO;

@Mapper
public interface UserQnaDAO {

	void insertQna(QnaDTO qnaDto);

	void insertQnaImage(QnaImagesDTO imgDto);
	
	List<String> findAllUsedQnaImageFilenames();

//	int qnaTotalCount(int userseq);

	// 사용자 qna 목록 조회(페이징 처리)
//	List<QnaDTO> qnaSelectAll(Map<String, Integer> paraMap);

	// 사용자 qna 목록 조회(페이징 처리)
	int getTotalCount(Map<String, Object> paraMap);

	// qna 총 개수
	List<QnaDTO> getPageQna(Map<String, Object> paraMap);

	// 각 문의글 별로 이미지 파일명 조회
	List<String> getQnaImages(Integer qnaseq);

}
<<<<<<< HEAD
>>>>>>> fc0a8a4 (finalproject First commit)
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
