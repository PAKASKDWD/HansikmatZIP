package com.spring.app.search.kimkc.service;

import org.springframework.data.domain.Page;

import com.spring.app.recipe.kimkc.domain.RecipeDTO;

public interface SearchService {

	// 검색한 레시피 리스트 갖고오기
	Page<RecipeDTO> getPageRecipes(int currentShowPageNo_int, int sizePerPage, String keyword, String cf_sort);

}
