package com.spring.app.recipe.kimkc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeTagDTO {

	private String tag_name;    // 태그명                
	private Long fk_recipeseq;  // 레시피 번호  
	
}
