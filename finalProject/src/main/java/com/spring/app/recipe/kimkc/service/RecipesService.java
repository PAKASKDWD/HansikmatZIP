package com.spring.app.recipe.kimkc.service;

import java.util.List;

import com.spring.app.classify.kimkc.domain.CookOrderDTO;
import com.spring.app.classify.kimkc.domain.FinishedImageDTO;
import com.spring.app.classify.kimkc.domain.RecipeDTO;

public interface RecipesService {

	// 이벤트 정보 가져오기
	RecipeDTO getRecipeDetail(String eventseq);

	// 레시피 완성 사진 갖고오기
	List<FinishedImageDTO> getFinishedImgList(String eventseq);

	// 레시피 요리 순서 갖고오기
	List<CookOrderDTO> getCookOrderList(String eventseq);

}
