package com.spring.app.recipe.km.model;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.recipe.km.domain.IngredientDTO;
import com.spring.app.recipe.km.domain.Ingredient_bundleDTO;
import com.spring.app.recipe.km.domain.RecipeDTO;

@Mapper
public interface RecipeDAO {

	// 레시피 테이블 등록
	int insertRecipe(RecipeDTO recipeDto);

	// 태그 테이블 등록
	int insertTag(RecipeDTO recipeDto);

	// 요리 순서 테이블 등록
	int insertCookOrder(RecipeDTO recipeDto);

	// 재료 꾸러미 테이블 등록
	int insertIngredientBundle(Ingredient_bundleDTO bundle);

	// 재료 테이블 등록
	int insertIngredient(IngredientDTO ingredient);

	// 완성 사진 테이블 등록
	int insertFinishedImage(RecipeDTO recipeDto);
	
	

	
}
