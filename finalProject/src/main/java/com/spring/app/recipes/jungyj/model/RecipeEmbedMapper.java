<<<<<<< HEAD
package com.spring.app.recipes.jungyj.model;

import java.util.List;

import com.spring.app.recipes.jungyj.domain.RecipeEmbedDto;

public interface RecipeEmbedMapper {

	// 공개/무료 레시피만 가져오기
	List<RecipeEmbedDto> selectPublicFreeRecipes(int limit);

	// 재료 목룍 조회
	List<String> selectIngredientsByRecipeSeq(Long recipeSeq);

	// 해시태그 목록 조회
	List<String> selectTagsByRecipeSeq(Long recipeSeq);

}
=======
package com.spring.app.recipes.jungyj.model;

import java.util.List;

import com.spring.app.recipes.jungyj.domain.RecipeEmbedDto;

public interface RecipeEmbedMapper {

	// 공개/무료 레시피만 가져오기
	List<RecipeEmbedDto> selectPublicFreeRecipes(int limit);

	// 재료 목룍 조회
	List<String> selectIngredientsByRecipeSeq(Long recipeSeq);

	// 해시태그 목록 조회
	List<String> selectTagsByRecipeSeq(Long recipeSeq);

}
>>>>>>> fc0a8a4 (finalproject First commit)
