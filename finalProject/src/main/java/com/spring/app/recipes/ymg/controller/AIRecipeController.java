package com.spring.app.recipes.ymg.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import com.spring.app.recipes.ymg.domain.RecipeDto;
import com.spring.app.recipes.ymg.service.RecipeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping(value = "/recipes/")
public class AIRecipeController {
    
	private final RecipeService service;

    @GetMapping("home")
	public String handleHome() {
    	return "recipes/home";
	}    
    
    @GetMapping("ingredientView")
    public String handleRecipes() {
        // 재료를 이용한 추천 메인 화면
    //  return "recipes/ingredientRecipe";
        return "recipes/ingredientRecipe_jQuery4";
    }

    @PostMapping("recommend")  // recommend 는 추천하다는 뜻이다.
    @ResponseBody
    public List<Map<String, Object>> handleRecommend(@RequestBody Map<String, Object> request) {
        // @RequestBody 는 입력받는 데이터 값이 JSON 형태의 문자열 이므로, 이것(JSON 형태의 문자열)을 자동적으로 자바 객체인 Map<String, Object> 으로 변형시켜주는 것이 @RequestBody 이다.  
        /*
           입력받는 데이터 값이 JSON 형태의 문자열인데 예를 들면 아래와 같다.
           "{
    		  "ingredients": ["소고기", "돼지고기", "닭고기"]
		    }" 
         */
    	
    	Object rawIngredients = request.get("ingredients");
        
        if ( !(rawIngredients instanceof List<?> rawList) || 
        	 rawList.isEmpty() || 
        	 rawList.stream().anyMatch(item -> !(item instanceof String))) {
            
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 재료가 없습니다.");
        }
        /*
           rawList는 Java 16부터 사용할 수 있는 instanceof 패턴 매칭(Pattern Matching for instanceof) 문법으로 선언된 변수입니다.
           
           rawIngredients instanceof List<?> rawList 
           ==> 이 코드는 두 가지 작업을 한 번에 수행합니다.
			1. rawIngredients가 List 타입인지 검사합니다.
			2. List 타입이라면 해당 객체를 rawList라는 변수로 사용할 수 있게 합니다.
			즉, rawList는 rawIngredients를 List<?> 타입으로 다루기 위해 선언한 변수입니다.
			
		   rawList라는 이름은 Java의 예약어나 특별한 명령어가 아닙니다. 개발자가 임의로 지정한 변수 이름입니다.
			
		   기존 Java 문법에서는 다음과 같이 작성했습니다.
		    Object rawIngredients = request.get("ingredients");
            if (rawIngredients instanceof List<?>) { // instanceof List<?>로 타입을 검사
			    List<?> rawList = (List<?>) rawIngredients; // (List<?>) rawIngredients로 형변환
			    System.out.println(rawList.size());
		    }
           
           그런데 Java 16부터는 이 작업을 간단하게 작성할 수 있습니다.
            Object rawIngredients = request.get("ingredients");
			if (rawIngredients instanceof List<?> rawList) {
			    System.out.println(rawList.size());
			}
			
			두 코드의 의미는 같습니다.
            차이점은 형변환을 직접 작성할 필요가 없다는 것입니다.
            
            <?>는 제네릭의 와일드카드(Wildcard)로, 리스트에 어떤 타입의 데이터가 들어 있는지 아직 확정하지 않았다는 의미입니다.
            즉, List<?>	은 요소의 타입이 정해지지 않은 List 라는 뜻입니다.
            
            if( !(rawIngredients instanceof List<?> rawList ) 를 해석하면 다음과 같습니다.
            ==> rawIngredients가 요소가 어떤 타입인지는 모르겠으나 어쨌든 List 타입인지 검사하고, 
                List 타입이 아니라면 if( !(false) ) 가 되어 true 가 되므로 if() { } 에서 { } 부분을 실행한다.   
                그런데 rawIngredients가 List 타입이라면 rawIngredients 은 이제부터 List<?> 타입으로 형변환 된 rawList라는 변수로 사용되어진다는 말이다.

            즉, rawIngredients 이 List 타입이 아니라면 throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 재료가 없습니다."); 을 실행함. 
             
            if( rawList.isEmpty() ) 이 실행되기 위해서는 앞부분의 !(rawIngredients instanceof List<?> rawList) 이 false 가 되어져야만 하므로
            rawIngredients가 List 타입이어야 하므로, rawIngredients 은 이제부터 List<?> 타입으로 형변환 된 rawList라는 변수로 사용되어지는 경우이다.
            if( rawList.isEmpty() ) 이 true 가 되어지는 경우는 rawList 에 저장된 요소가 하나라도 없는 경우이다.
            즉,  rawList 에 저장된 요소가 하나라도 없는 경우라면 throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 재료가 없습니다."); 을 실행함. 
            
            if ( rawList.stream().anyMatch(item -> !(item instanceof String)) ) 이 실행되기 위해서는 앞부분의 rawList.isEmpty() 이 false 가 되어져야만 하므로 
            rawList 에 저장된 데이터가 존재하는 경우이다.
            if ( rawList.stream().anyMatch(item -> !(item instanceof String)) ) 이 true 가 되어지는 경우는 
            rawList 의 요소중 한개라도 String 타입이 아닌 요소가 존재하는 경우이다.
            즉, rawList 의 요소중 한개라도 String 타입이 아닌 요소가 존재하면 throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 재료가 없습니다."); 을 실행함. 
            
            anyMatch()          : 조건을 만족하는 요소가 하나라도 있는지 검사하여 검사 결과를 boolean 타입으로 반환합니다.
            item                : Stream에서 전달받은 각각의 요소
            ->	                : 람다식 연산자
            instanceof String	: 해당 요소가 String 타입인지 검사
            !	                : 검사 결과를 반대로 변경
           
           
           HTTP 오류 상태 코드를 전달할 수 있도록 ResponseStatusException을 적용했습니다.
			- 잘못된 재료 요청: HTTP 400
			- 레시피를 찾을 수 없는 경우: HTTP 404
			- 서비스 처리 중 예외 발생: HTTP 500
			
			
		   new ResponseStatusException(HttpStatus.BAD_REQUEST, "선택한 재료가 없습니다."); 은 
		   Spring Boot에서 클라이언트가 잘못된 데이터를 요청했을 때 HTTP 400 오류를 발생시키는 코드입니다. 
		   특히 HttpStatus.BAD_REQUEST는 HTTP 상태 코드 400(Bad Request) 을 의미합니다.
		   
		   ResponseStatusException	==> HTTP 응답 상태 코드를 지정할 수 있는 Spring Framework에서 제공하는 예외 클래스
           HttpStatus.BAD_REQUEST	==> HTTP 400 오류 상태
           "선택한 재료가 없습니다."     ==>	예외 발생 이유를 나타내는 문자열
			
		   "HTTP 상태 코드" 는 서버가 클라이언트의 요청을 처리한 결과를 숫자로 알려주는 것입니다.
			주요 상태 코드를 정리하면 다음과 같습니다.
			----------------------------------------------------------
			상태 코드		이름						의미
			----------------------------------------------------------
			200			OK						요청 처리 성공
			201			Created					새로운 리소스 생성 성공
			400			Bad Request				잘못된 요청
			401			Unauthorized			인증 필요 또는 인증 실패
			403			Forbidden				접근 권한 없음
			404			Not Found				요청한 리소스를 찾을 수 없음
			405			Method Not Allowed		허용되지 않는 HTTP 메서드
			500			Internal Server Error	서버 내부 오류	
			-----------------------------------------------------------
			
			// HTTP 400
			throw new ResponseStatusException(
			    HttpStatus.BAD_REQUEST,
			    "잘못된 요청입니다."
			);
			
			// HTTP 404
			throw new ResponseStatusException(
			    HttpStatus.NOT_FOUND,
			    "레시피를 찾을 수 없습니다."
			);
			
			// HTTP 500
			throw new ResponseStatusException(
			    HttpStatus.INTERNAL_SERVER_ERROR,
			    "서버에서 오류가 발생했습니다."
			);
			
		    >> jQuery 4.0에서 HTTP 400을 처리하는 방법 <<
			$.ajax({
			    url: '/recipes/recommend',
			    type: 'POST',
			    contentType: 'application/json',
			    dataType: 'json',
			    data: JSON.stringify({
			        ingredients: []
			    }),
			    success: function(data) {
			        console.log('추천 성공', data);
			    },
			    error: function(xhr) {
			        if (xhr.status === 400) {
			            alert('선택한 재료가 없습니다.');
			        } else {
			            alert('서버 오류가 발생했습니다.');
			        }
			    }
			});
		    	
		   xhr은 XMLHttpRequest의 약자입니다. XMLHttpRequest는 JavaScript에서 서버와 HTTP 통신을 수행하기 위해 사용하는 객체입니다.	 
           즉, 다음 문자열을 줄여서 만든 이름입니다.
		   - X : XML
		   - H : HTTP
		   - R : Request
		   		  
		   여기서 xhr은 서버와의 HTTP 통신 결과를 확인할 수 있는 객체를 전달받는 매개변수입니다.
		   xhr은 개발자가 정한 매개변수 이름이므로 다른 이름으로 변경할 수 있습니다.
		   error: function(response) {
		        if (response.status === 400) {
		            alert('선택한 재료가 없습니다.');
		        } else {
		            alert('서버 오류가 발생했습니다.');
		        }
		    }
			
		   정상적인 응답은 List<Map<String, Object>> 또는 Map<String, Object>로 반환되며, Spring Boot가 JSON으로 변환합니다. 
         */

        List<String> ingredients = rawList.stream().map(item -> (String) item).toList();
        
        try {
            return service.recommendRecipes(ingredients);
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
