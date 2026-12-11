<<<<<<< HEAD
<<<<<<< HEAD
package com.spring.app.recipes.jungyj.controller;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.recipes.jungyj.service.RecipeService;
import com.spring.app.recipes.jungyj.service.RefrigeratorService;
import com.spring.app.recipes.jungyj.service.recipeEmbedSyncService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping(value = "/recipes/")
public class AIRecipeController {
    
	private final RecipeService service;
    
	private final recipeEmbedSyncService recipeEmbedSyncService;
	
	private final RefrigeratorService refrigeratorService;
	
	@Value("${ai.server.url}")
	private String aiServerUrl;
	
	@PreAuthorize("isAuthenticated()")
    @GetMapping("ingredientView")
    public String handleRecipes() {
        // 재료를 이용한 추천 메인 화면
    //  return "recipes/ingredientRecipe";
        return "recipes/jungyj/ingredientRecipe";
    }

    @SuppressWarnings("unchecked")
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
        
        try {
        	// AI 서버로 요청 그대로 전달
        	// RestClient 는 기존 RestTemplate 대신 사용
        	// Java 객체에서 HTTP 호출을 위해 사용하는 것임
        	// RestClient 는 체이닝 기법을 써서 더 효과적임
        	SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        	factory.setConnectTimeout(Duration.ofSeconds(5));
        	factory.setReadTimeout(Duration.ofSeconds(180));

        	RestClient restClient = RestClient.builder()
        	        .requestFactory(factory)
        	        .build();
        	Map<String, Object> payload = Map.of(
        			"ingredients", ingredients,
        			"question", question);
        
        	return restClient.post()
        			.uri(aiServerUrl + "/hansikmatzip/recipes/recommend")                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});      

        } catch (Exception e) {
        	log.error("AI 서버(8004) 호출 실패 : " + e);
        	throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "AI 서버 연결 중 오류가 발생했습니다.", e);
        }

    }

    
    // 페이지 로드시 로그인한 회원의 저장된 냉장고 재료를 불러오기 위함
    // @AuthenticationPrincipal로 현재 회원의 userseq를 꺼내 조회
    // JSON 문자열 배열(["소고기", "양파", ...]) 반환
    @PreAuthorize("isAuthenticated()")
    @GetMapping("fridge")
    @ResponseBody
    public List<String> getFridge(@AuthenticationPrincipal CustomUserDetails_kth userDetails) {
        return refrigeratorService.getFridgeIngredients(userDetails.getUserseq());
    }

    // 프론트에서 '냉장고 저장' 클릭 시 현재 선택된 재료 목록을 DB에 반영하기 위함
    // 요청 본문에서 ingredients 리스트를 꺼내 트랜잭션으로 동기화 저장 후 결과 반환
    // 저장된 개수(savedCount)와 저장 목록(ingredients)을 JSON으로 응답
    @PreAuthorize("isAuthenticated()")
    @PostMapping("fridge")
    @ResponseBody
    public Map<String, Object> saveFridge(
            @AuthenticationPrincipal CustomUserDetails_kth userDetails,
            @RequestBody Map<String, List<String>> request) {

        List<String> ingredients = request.get("ingredients");
        List<String> saved = refrigeratorService.saveFridgeIngredients(userDetails.getUserseq(), ingredients);

        return Map.of(
                "savedCount", saved.size(),
                "ingredients", saved
        );
    }
    
    @GetMapping("embed-sync")
    @ResponseBody
    public String handleEmbedSync(@RequestParam(defaultValue = "15") int limit) {
        try {
            return recipeEmbedSyncService.syncSampleRecipes(limit);
        } catch (Exception e) {
            log.error("AI 서버(8004) 레시피 적재 실패 : " + e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "AI 서버 레시피 적재 중 오류가 발생했습니다.", e);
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

}
=======
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
package com.spring.app.recipes.jungyj.controller;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.spring.app.recipes.jungyj.service.RecipeService;
import com.spring.app.recipes.jungyj.service.recipeEmbedSyncService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping(value = "/recipes/")
public class AIRecipeController {
    
	private final RecipeService service;
    
	private final recipeEmbedSyncService recipeEmbedSyncService;
	
	@Value("${ai.server.url}")
	private String aiServerUrl;
	
    @GetMapping("ingredientView")
    public String handleRecipes() {
        // 재료를 이용한 추천 메인 화면
    //  return "recipes/ingredientRecipe";
        return "recipes/jungyj/ingredientRecipe";
    }

    @SuppressWarnings("unchecked")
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
        
        try {
        	// AI 서버로 요청 그대로 전달
        	// RestClient 는 기존 RestTemplate 대신 사용
        	// Java 객체에서 HTTP 호출을 위해 사용하는 것임
        	// RestClient 는 체이닝 기법을 써서 더 효과적임
        	SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        	factory.setConnectTimeout(Duration.ofSeconds(5));
        	factory.setReadTimeout(Duration.ofSeconds(180));

        	RestClient restClient = RestClient.builder()
        	        .requestFactory(factory)
        	        .build();
        	Map<String, Object> payload = Map.of(
        			"ingredients", ingredients,
        			"question", question);
        
        	return restClient.post()
        			.uri(aiServerUrl + "/hansikmatzip/recipes/recommend")                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});      

        } catch (Exception e) {
        	log.error("AI 서버(8004) 호출 실패 : " + e);
        	throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "AI 서버 연결 중 오류가 발생했습니다.", e);
        }
        
    	

    }

    @GetMapping("embed-sync")
    @ResponseBody
    public String handleEmbedSync(@RequestParam(defaultValue = "15") int limit) {
        try {
            return recipeEmbedSyncService.syncSampleRecipes(limit);
        } catch (Exception e) {
            log.error("AI 서버(8004) 레시피 적재 실패 : " + e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "AI 서버 레시피 적재 중 오류가 발생했습니다.", e);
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

}
<<<<<<< HEAD
>>>>>>> fc0a8a4 (finalproject First commit)
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
