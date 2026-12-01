package com.spring.app.recipe.kimkc.domain;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngredientBundleDTO {	// 재료 묶음 테이블

	private Long ingredient_bundleseq;       // 재료묶음번호               
	private Long fk_recipeseq;               // 레시피번호  
	private String ingredient_bundle_name;   // 재료묶음명
	private Long ingredient_bundle_order;    // 노출순서 
	
	// 자식 리스트 추가
    private List<IngredientDTO> ingredientList;
}
