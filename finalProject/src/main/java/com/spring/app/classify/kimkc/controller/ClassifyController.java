package com.spring.app.classify.kimkc.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.classify.kimkc.service.ClassifyService;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(value="/classify/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class ClassifyController {

	
	private final ClassifyService service;
	
	// 분류 화면 
	@GetMapping("list")
	public ModelAndView list(ModelAndView mav,
							@RequestParam Map<String, String> map,
							@RequestParam(name="currentShowPageNo", defaultValue = "1") String currentShowPageNo,
							HttpServletRequest request) {
		

		int sizePerPage = 20;       // 한 페이지당 20개
	    int totalPage = 0;          // 검색한 레시피 총 페이지수
	    long totalDataCount = 0;    // 웹에 뿌려줄 검색 레시피 총 개수

	    // 1. 문자, 0, 음수 방어 (일단 숫자로 안전하게 변환)
	    int currentShowPageNo_int = 1;
	    try {
	        currentShowPageNo_int = Integer.parseInt(currentShowPageNo);
	        if (currentShowPageNo_int < 1) {
	            currentShowPageNo_int = 1;
	        }
	    } catch (NumberFormatException e) {
	        currentShowPageNo_int = 1;
	    }

	    // 2. 검색 조건에 맞는 총 레시피 수 먼저 알아오기 (이때는 페이지 번호가 필요 없음)
	    totalDataCount = service.getTotalDataCount(map);
	    mav.addObject("totalDataCount", totalDataCount);

	    // 3. 총 페이지 수 구하기
	    totalPage = (int) Math.ceil((double) totalDataCount / sizePerPage);

	    // 4. 전체 페이지 수를 초과한 입력 방어 (예: 총 5페이지인데 ?currentShowPageNo=99 입력 시)
	    if (totalPage > 0 && currentShowPageNo_int > totalPage) {
	        currentShowPageNo_int = totalPage;
	    }

	    // 5. ★ 모든 검증/보정이 끝난 최종 페이지 번호를 map에 넣기!
	    map.put("currentShowPageNo", String.valueOf(currentShowPageNo_int));
	    map.put("sizePerPage", String.valueOf(sizePerPage));

	    // 6. 보정된 페이지 번호로 레시피 목록 갖고오기
	    List<RecipeDTO> recipeList = service.getRecipeList(map);

	    mav.addObject("recipeList", recipeList);
	    mav.addObject("resultMap", map);
		
		
		
		
		
		// ============= 페이지바 만들기 ================//
	    String pageBar = "";
		int blockSize = 10;
        // blockSize 는 1개 블럭(토막)당 보여지는 페이지번호의 개수이다.
        /*
                        1  2  3  4  5  6  7  8  9 10 [다음][마지막]  -- 1개블럭
           [맨처음][이전]  11 12 13 14 15 16 17 18 19 20 [다음][마지막]  -- 1개블럭
           [맨처음][이전]  21 22 23
        */
        
        int loop = 1;
        /*
            loop는 1부터 증가하여 1개 블럭을 이루는 페이지번호의 개수[ 지금은 10개(== blockSize) ] 까지만 증가하는 용도이다.
         */
        
        int pageno = ((currentShowPageNo_int - 1)/blockSize) * blockSize + 1;
        // *** !! 공식이다. !! *** //
        
     /*
         1  2  3  4  5  6  7  8  9  10  -- 첫번째 블럭의 페이지번호 시작값(pageno)은 1 이다.
         11 12 13 14 15 16 17 18 19 20  -- 두번째 블럭의 페이지번호 시작값(pageno)은 11 이다.
         21 22 23 24 25 26 27 28 29 30  -- 세번째 블럭의 페이지번호 시작값(pageno)은 21 이다.
         
         currentShowPageNo         pageno
        ----------------------------------
              1                      1 = ((1 - 1)/10) * 10 + 1
              2                      1 = ((2 - 1)/10) * 10 + 1
              3                      1 = ((3 - 1)/10) * 10 + 1
              4                      1
              5                      1
              6                      1
              7                      1 
              8                      1
              9                      1
              10                     1 = ((10 - 1)/10) * 10 + 1
             
              11                    11 = ((11 - 1)/10) * 10 + 1
              12                    11 = ((12 - 1)/10) * 10 + 1
              13                    11 = ((13 - 1)/10) * 10 + 1
              14                    11
              15                    11
              16                    11
              17                    11
              18                    11 
              19                    11 
              20                    11 = ((20 - 1)/10) * 10 + 1
              
              21                    21 = ((21 - 1)/10) * 10 + 1
              22                    21 = ((22 - 1)/10) * 10 + 1
              23                    21 = ((23 - 1)/10) * 10 + 1
              ..                    ..
              29                    21
              30                    21 = ((30 - 1)/10) * 10 + 1
     */
        

        pageBar = "<ul class='pagination pagination-sm mb-0'>";
        String ctxPath = request.getContextPath();
        String url = ctxPath + "/classify/list";
        
        // === [맨처음][이전] 만들기 === //	
        if(pageno != 1) {
           pageBar += "<li class='page-item'><a class='page-link text-dark' href='javascript:goSearch(1)'>[맨처음]</a></li>";
           pageBar += "<li class='page-item'><a class='page-link text-dark' href='javascript:goSearch("+(pageno-1)+")'>[이전]</a></li>"; 
        }
        
        while( !(loop > blockSize || pageno > totalPage) ) {
           
           if(pageno == currentShowPageNo_int) {
              pageBar += "<li class='page-item active'><a class='page-link bg-dark border-dark'>"+pageno+"</a></li>";
           }
           else {
              pageBar += "<li class='page-item'><a class='page-link text-dark' href='javascript:goSearch("+pageno+")'>"+pageno+"</a></li>"; 
           }
           
           loop++;
           pageno++;
        }// end of while------------------------
        
        // === [다음][마지막] 만들기 === //
        if(pageno <= totalPage) {
           pageBar += "<li class='page-item'><a class='page-link text-dark' href='javascript:goSearch("+pageno+")'>[다음]</a></li>";
           pageBar += "<li class='page-item'><a class='page-link text-dark' href='javascript:goSearch("+totalPage+")'>[마지막]</a></li>"; 
        }
        
        pageBar += "</ul>";
        
        mav.addObject("pageBar", pageBar);
		
		
        // ============= 페이지바 만들기 끝 ================//
		
		

		
		
		
		mav.setViewName("classify/kimkc/recipe_classify");
		//  src/main/resources/templates/classify/kimkc/recipe_classify.html 페이지를 만들어야 한다.
		return mav;
	}
	
	
	
	
	
	
	
}
