package com.spring.app.search.kimkc.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.search.kimkc.service.SearchService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(value="/search/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class SearchController {

	
	private final SearchService service;
	
	@GetMapping("list")
	public ModelAndView getRecipeListByKeyword(ModelAndView mav,
												@RequestParam(name="keyword", defaultValue = "") String keyword,
												@RequestParam(name="pageno", defaultValue = "1") String currentShowPageNo) {
		
		int sizePerPage = 4; 		// 페이지당 개수
		int currentShowPageNo_int = Integer.parseInt(currentShowPageNo);
		int totalPage = 0;        // 전체 페이지 개수
		long totalDataCount = 0;  // 전체 데이터의 개수
		String pageBar = "";      // 페이지바
		
		
		// 검색한 레시피 리스트 갖고오기
		Page<Recipe> pageRecipes = service.getPageRecipes(currentShowPageNo_int, sizePerPage, keyword);
		
		
		
		mav.setViewName("search/kimkc/recipe_search");
		return mav;
	}
}
