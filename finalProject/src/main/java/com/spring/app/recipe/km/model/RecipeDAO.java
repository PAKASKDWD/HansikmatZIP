package com.spring.app.recipe.km.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.recipe.km.domain.Cook_orderDTO;
import com.spring.app.recipe.km.domain.Finished_imageDTO;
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
	
	
	// 레시피 기본 정보
	RecipeDTO getRecipe(Integer recipeseq);

	// 재료 꾸러미
	List<Ingredient_bundleDTO> getIngredientBundleList(Integer recipeseq);

	// 꾸러미별 재료
	List<IngredientDTO> getIngredientList(Integer ingredient_bundleseq);

	// 요리 순서
	List<Cook_orderDTO> getCookOrderList(Integer recipeseq);

	// 완성 사진
	List<Finished_imageDTO> getFinishedImageList(Integer recipeseq);

	// 태그
	List<String> getTagList(Integer recipeseq);

	int recipeUpdate(RecipeDTO recipeDto);

	void deleteIngredient(Integer recipeseq);

	void deleteIngredientBundle(Integer recipeseq);

	void deleteCookOrder(Integer recipeseq);

	void deleteFinishedImage(Integer recipeseq);

	void deleteRecipeTag(Integer recipeseq);
	
	

	
}
