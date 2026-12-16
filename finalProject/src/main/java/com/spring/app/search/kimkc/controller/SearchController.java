package com.spring.app.search.kimkc.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.search.kimkc.service.SearchRankService;
import com.spring.app.search.kimkc.service.SearchService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(value="/search/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class SearchController {

	
	private final SearchService service;
	private final SearchRankService searchRankService;
	
	@GetMapping("list")
	public ModelAndView getRecipeListByKeyword(ModelAndView mav,
												@RequestParam(name="keyword", defaultValue = "") String keyword,
												@RequestParam(name="cf_sort", defaultValue = "최신순") String cf_sort,
												@RequestParam(name="pageno", defaultValue = "1") String currentShowPageNo,
												HttpServletRequest request) {
		
		int sizePerPage = 20; 		// 페이지당 개수
		int currentShowPageNo_int = 1;
		int totalPage = 0;        // 전체 페이지 개수
		long totalDataCount = 0;  // 전체 데이터의 개수
		String pageBar = "";      // 페이지바
		
		// 1. 잘못된 페이지 번호 방어 (문자열, 0, 음수 입력 시 1페이지로 보정)
	    try {
	        currentShowPageNo_int = Integer.parseInt(currentShowPageNo);
	        if (currentShowPageNo_int < 1) {
	            currentShowPageNo_int = 1;
	        }
	    } catch (NumberFormatException e) {
	        currentShowPageNo_int = 1;
	    }
	    
	    // 2. (권장) 정렬 기준(cf_sort) 방어 - 허용되지 않은 정렬 값이 들어오면 기본값으로 고정
	    if (!List.of("최신순", "조회순").contains(cf_sort)) { // 실제 사용하는 정렬 옵션명으로 맞추세요
	        cf_sort = "조회순";
	    }
		
		// 검색한 레시피 리스트 갖고오기
		Page<RecipeDTO> pageRecipes = service.getPageRecipes(currentShowPageNo_int, sizePerPage, keyword, cf_sort);

		totalPage = pageRecipes.getTotalPages();
		
		// 4. 전체 페이지 수를 초과한 페이지 번호 입력 시 마지막 페이지로 재조회
	    if (totalPage > 0 && currentShowPageNo_int > totalPage) {
	        currentShowPageNo_int = totalPage;
	        pageRecipes = service.getPageRecipes(currentShowPageNo_int, sizePerPage, keyword, cf_sort);
	    }
	    
		totalDataCount = pageRecipes.getTotalElements();
		mav.addObject("totalDataCount", totalDataCount);
		
		List<RecipeDTO> recipeDtoList = pageRecipes.getContent();
		mav.addObject("recipeDtoList", recipeDtoList);
		
		
		
		// 검색어 조회수 반영하기
		// 검색어가 비어있지 않고, 1페이지인 경우에만 조회수를 증가시킨다.
		if (!keyword.isBlank() && currentShowPageNo_int == 1) {
		    if (searchRankService.canCountSearch(keyword, request.getSession())) {
		        searchRankService.increaseViewAsync(keyword);
		    }
		}
		
			
		
		
		
		
		
		// ========== 페이지바 만들기 시작 =========== //
		int blockSize = 10;
		int loop = 1;
		int pageno = ((currentShowPageNo_int - 1) / blockSize) * blockSize + 1;
		
		String ctxPath = request.getContextPath();
		String url = ctxPath + "/search/list";
		
		// 한글/특수문자 URL 인코딩
		String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
		String encodedSort = URLEncoder.encode(cf_sort, StandardCharsets.UTF_8);
		
		pageBar = "<ul class='pagination pagination-sm mb-0'>";
		
		// === [맨처음][이전] 만들기 === //	
		if (pageno != 1) {
			pageBar += "<li class='page-item'><a class='page-link text-dark' href='" + url + "?pageno=1&keyword=" + encodedKeyword + "&cf_sort=" + encodedSort + "'>[맨처음]</a></li>";
			pageBar += "<li class='page-item'><a class='page-link text-dark' href='" + url + "?pageno=" + (pageno - 1) + "&keyword=" + encodedKeyword + "&cf_sort=" + encodedSort + "'>[이전]</a></li>"; 
		}
		
		while (!(loop > blockSize || pageno > totalPage)) {
			if (pageno == currentShowPageNo_int) {
				pageBar += "<li class='page-item active'><a class='page-link bg-dark border-dark'>" + pageno + "</a></li>";
			} else {
				pageBar += "<li class='page-item'><a class='page-link text-dark' href='" + url + "?pageno=" + pageno + "&keyword=" + encodedKeyword + "&cf_sort=" + encodedSort + "'>" + pageno + "</a></li>"; 
			}
			loop++;
			pageno++;
		}
		
		// === [다음][마지막] 만들기 === //
		if (pageno <= totalPage) {
			pageBar += "<li class='page-item'><a class='page-link text-dark' href='" + url + "?pageno=" + pageno + "&keyword=" + encodedKeyword + "&cf_sort=" + encodedSort + "'>[다음]</a></li>";
			pageBar += "<li class='page-item'><a class='page-link text-dark' href='" + url + "?pageno=" + totalPage + "&keyword=" + encodedKeyword + "&cf_sort=" + encodedSort + "'>[마지막]</a></li>"; 
		}
		
		pageBar += "</ul>";
		
		mav.addObject("pageBar", pageBar);
		// ========== 페이지바 만들기 종료 =========== //
        
        
        // 검색기준 유지하기
        mav.addObject("keyword", keyword);
        mav.addObject("cf_sort", cf_sort);
        
        
        
        mav.setViewName("search/kimkc/recipe_search");
		return mav;
		
		
		
		
	}
}
