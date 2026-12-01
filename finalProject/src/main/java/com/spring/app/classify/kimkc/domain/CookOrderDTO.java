package com.spring.app.classify.kimkc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookOrderDTO {

	private Long cook_orderseq;             // 요리순서번호                
	private Long fk_recipeseq;              // 레시피번호  
	private Long cook_order_step;           // 단계순서 
	private String cook_description;        // 요리설명
	private String cook_original_filename;  // 순서 사진 원본 파일명
	private String cook_stored_filename;    // 순서 사진 저장 파일명
	private String order_tip;               // 순서 팁
	private Long timer;                     // 타이머 초
	
	
}
