package com.spring.app.recipe.kimkc.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;

@Mapper
public interface RecipesDAO {

	// 리뷰 평점 구하기
	Double getAvgRating(String recipeseq);
	
	// 레시피 완성사진 갖고오기
	List<FinishedImageDTO> getFinishedImgList(String recipeseq);

	// 레시피 요리순서 갖고오기
	List<CookOrderDTO> getCookOrderList(String recipeseq);

	// 재료 묶음 및 재료 갖고오기
	List<IngredientBundleDTO> getIngredientBundleList(String recipeseq);

	// 레시피 태그 목록 갖고오기
	List<RecipeTagDTO> getTagList(String recipeseq);

	// 레시피 댓글 목록 갖고오기
	List<RecipeCommentDTO> getCommentList(String recipeseq);

	// 레시피 리뷰 목록 갖고오기
	List<RecipeReviewDTO> getReviewList(String recipeseq);

	// 레시피 스크랩 수 갖고오기
	Long getScrapCount(String recipeseq);

	

}
