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

import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.search.kimkc.service.SearchService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(value="/search/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class SearchController {

	
	private final SearchService service;
	
	@GetMapping("list")
	public ModelAndView getRecipeListByKeyword(ModelAndView mav,
												@RequestParam(name="keyword", defaultValue = "") String keyword,
												@RequestParam(name="cf_sort", defaultValue = "최신순") String cf_sort,
												@RequestParam(name="pageno", defaultValue = "1") String currentShowPageNo,
												HttpServletRequest request) {
		
		int sizePerPage = 4; 		// 페이지당 개수
		int currentShowPageNo_int = Integer.parseInt(currentShowPageNo);
		int totalPage = 0;        // 전체 페이지 개수
		long totalDataCount = 0;  // 전체 데이터의 개수
		String pageBar = "";      // 페이지바
		
		
		// 검색한 레시피 리스트 갖고오기
		Page<Recipe> pageRecipes = service.getPageRecipes(currentShowPageNo_int, sizePerPage, keyword, cf_sort);
		
		
		totalPage = pageRecipes.getTotalPages();
		
		totalDataCount = pageRecipes.getTotalElements();
		mav.addObject("totalDataCount", totalDataCount);
		
		
		List<Recipe> recipeList = pageRecipes.getContent();
		
		List<RecipeDTO> recipeDtoList = recipeList.stream()
				.map(entity -> RecipeDTO.builder()
						.recipeseq(entity.getRecipeSeq())
						.r_subject(entity.getRSubject())
						.fk_userseq(entity.getUser().getUserseq())
						.nickname(entity.getUser().getNickname())
						.profile_sysfilename(entity.getUser().getProfileSysfilename())
						.r_imgname(entity.getRImgName())
						.r_views(entity.getRViews())
						.paid_check(entity.getPaidCheck())
						.build())
				.toList();
		
		mav.addObject("recipeDtoList", recipeDtoList);
		
		
		
		
		
		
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
