package com.spring.app.recipe.kimkc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngredientDTO {	// 재료 테이블

	private Long ingredientseq;             // 재료번호                
	private Long fk_ingredient_bundleseq;   // 재료묶음번호  
	private String ingredient_name;         // 재료명 
	private String unit;                    // 단위 
	private Double quantity;                  // 수량 
	private String calorie;                 // 칼로리 
	private Long ingredient_order;          // 노출순서 
	private String ing_note;                // 비고 
	
}
