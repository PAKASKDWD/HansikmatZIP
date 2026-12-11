package com.spring.app.recipe.kimkc.domain;

import java.time.LocalDateTime;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeReviewDTO {
	
	private Long reviewseq;                			// 리뷰번호                
	private Long fk_recipeseq;            			// 레시피번호  
	private Long fk_userseq;               			// 회원번호 
	private Long review_rating;            			// 별점 
	private String review_content;           		// 내용 
	private String review_origin_file_name;  		// 리뷰 사진 원본 파일명 
	private String review_file_name;         		// 리뷰 사진 저장 파일명 
	private String review_reply_content;     		// 작성자 답글 내용 
	private LocalDateTime review_reply_created_at;  // 작성자 답글 일시 
	private LocalDateTime review_created_at;        // 작성 일시
	
	private MultipartFile reviewImage;				// 실제 이미지 파일
	private boolean deleteImage;					// 리뷰 수정 시, 기존 이미지를 지웠는가 여부
	
	// join 해올거
    private String nickname; 			// 닉네임(join)
    private String profile_sysfilename;	// 프로필 시스템파일명(join)
	
}
