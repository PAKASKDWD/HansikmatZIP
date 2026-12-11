package com.spring.app.recipe.km.service;

import com.spring.app.recipe.km.domain.RecipeDTO;

public interface RecipeService {

	// 레시피 등록
	int recipeRegister(RecipeDTO recipeDto);

	// 레시피 수정 목록 가져오기 
	RecipeDTO getRecipe(Integer recipeseq);

	// 레시피 수정
	int recipeUpdate(RecipeDTO recipeDto);


}
