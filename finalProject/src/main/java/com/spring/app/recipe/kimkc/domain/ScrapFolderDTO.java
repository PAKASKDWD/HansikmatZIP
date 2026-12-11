package com.spring.app.recipe.kimkc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrapFolderDTO {

	private Long folderseq; 	  // 폴더번호                
	private	Long fk_userseq;      // 회원번호  
	private	String folder_name;   // 폴더명 

	private Long recipecount;	  // 폴더 내 레시피수
	private Long isscrapped;	  // 스크랩 폴더 조회시, 해당 레시피를 스크랩 했는지 여부
	
}
