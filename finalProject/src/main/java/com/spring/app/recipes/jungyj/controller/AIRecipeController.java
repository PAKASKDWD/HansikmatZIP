package com.spring.app.recipes.jungyj.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import com.spring.app.recipes.jungyj.domain.RecipeDto;
import com.spring.app.recipes.jungyj.service.RecipeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping(value = "/recipes/")
public class AIRecipeController {
    
	private final RecipeService service;
    
    @GetMapping("ingredientView")
    public String handleRecipes() {
        // 재료를 이용한 추천 메인 화면
    //  return "recipes/ingredientRecipe";
        return "recipes/jungyj/ingredientRecipe";
    }

    @PostMapping("recommend")  // recommend 는 추천하다는 뜻이다.
    @ResponseBody
    public List<Map<String, Object>> handleRecommend(@RequestBody Map<String, Object> request) {
        // @RequestBody 는 입력받는 데이터 값이 JSON 형태의 문자열 이므로, 이것(JSON 형태의 문자열)을 자동적으로 자바 객체인 Map<String, Object> 으로 변형시켜주는 것이 @RequestBody 이다.  
        // 현재 재료 배열과 질문을 같이 보내기 때문에 Map을 사용해서 받음
    	/*
           입력받는 데이터 값이 JSON 형태의 문자열인데 예를 들면 아래와 같다.
           "{
    		  "ingredients": ["소고기", "돼지고기", "닭고기"]
		    }" 
         */
    	
    	// 재료 배열
    	// 현재 프론트에서 List로 오는 것을 확인 할 수 있어 그냥 넘겨버림
    	@SuppressWarnings("unchecked")
		List<String> ingredients =  (List<String>) request.get("ingredients");
    	
    	// 질문
        String question = request.get("question") == null
                ? ""
                : String.valueOf(request.get("question")).trim();

        
    	/*
    	System.out.println("~~~확인용 ingredients : "+ ingredients.toString());
    	System.out.println("~~~확인용 question : "+ question);
    	
    	~~~확인용 ingredients : [돼지고기, 닭고기, 햄]
	    ~~~확인용 question : 테스트입니다. 잘 보내지나요?
    	*/
    	
//      각 재료가 null이 아니고, 공백 제거 시 완성된 한글만 있는지 이중 검사
        for (String item : ingredients) {
            if (item == null || !item.replaceAll("\\s+", "").matches("^[가-힣]+$")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "재료는 완성된 한글로만 입력해 주세요.");
            }
        }
        
        // ? 는 어떤 자료형이 와도 전부 받는다는 제네릭
        // intanceof List<> 는 java 16+부터 도입됨, 해당 리스트가 정말 List타입인지 확인하는 것임
        if ( !(ingredients instanceof List<?> rawList) || 
        	   rawList.isEmpty() || 
        	   rawList.stream().anyMatch(item -> !(item instanceof String))) {
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 재료가 없습니다.");
        }
        /*
           HTTP 오류 상태 코드를 전달할 수 있도록 ResponseStatusException을 적용
			- 잘못된 재료 요청: HTTP 400 --> 현재 BAD_REQUEST 를 보내르모 400 에러로 보냄
         */
        
        if (question.length() > 200) {
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "질문은 200자 이내로 입력해 주세요.");
        }


        
        try {
            return service.recommendRecipes(ingredients, question);
            // 직접 List<Map<String, Object>> 으로 반환합니다.
        } catch (Exception e) {
            log.error("handleRecommend : ", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "레시피 추천 중 오류가 발생했습니다.", e);
        }
    }

    
    @GetMapping("searchView")
    public String handleSearchForm() {
        // 레시피 검색을 이용한 추천 메인 화면
    //  return "recipes/searchRecipe";
        return "recipes/searchRecipe_jQuery4";
    }

    @PostMapping("search")
    @ResponseBody
    public List<Map<String, Object>> handleSearch(@RequestBody Map<String, String> request) {
        String keyword = request.get("keyword");
        try {
            // JSON 배열을 직접 반환합니다.
            return service.recommendRecipes(keyword);
        } catch (Exception e) {
            log.error("handleSearch : ", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "레시피 검색 중 오류가 발생했습니다.", e);
        }
    }

    @GetMapping("{id}")
    @ResponseBody
    public Map<String, Object> handleDetailRecommend(@PathVariable("id") String rcp_seq) {
        try {
            RecipeDto recipe = service.findById(rcp_seq);
            if (recipe == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "해당 레시피를 찾을 수 없습니다.");
            }

            Map<String, Object> map = new HashMap<>();
            map.put("recipe", recipe);
            return map;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("handleDetailRecommend : ", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "조리 상세 조회 중 오류가 발생했습니다.", e);
        }
    }
}
