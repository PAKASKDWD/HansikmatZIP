package com.spring.app.classify.kimkc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinishedImageDTO {

	private Long finished_imageseq;        // 완성 사진 번호               
	private Long fk_recipeseq;             // 레시피 번호  
	private String rcp_original_file_name; // 사진 원본 파일명  
	private String rcp_stored_file_name;   // 사진 저장 파일명 
	
	
	
}
