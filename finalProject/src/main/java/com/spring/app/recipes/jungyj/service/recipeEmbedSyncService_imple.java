<<<<<<< HEAD
<<<<<<< HEAD
package com.spring.app.recipes.jungyj.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.spring.app.recipes.jungyj.domain.RecipeEmbedDto;
import com.spring.app.recipes.jungyj.model.RecipeEmbedMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class recipeEmbedSyncService_imple implements recipeEmbedSyncService {

	private final RecipeEmbedMapper recipeEmbedMapper;
	
	@Value("${ai.server.url}")
	private String aiServerUrl;
	
	public String syncSampleRecipes(int limit) throws Exception {

		// 공개/ 무료 레시피 기본 정보 조회
		List<RecipeEmbedDto> recipes = recipeEmbedMapper.selectPublicFreeRecipes(limit);
		
		if(recipes.isEmpty()) {
			return "적재할 공개/무료 레시피가 없습니다.";
		}
		
		// 레시피별 재료 목록 & 태그 목록 채우기
		for(RecipeEmbedDto recipe : recipes) {
			recipe.setIngredients(recipeEmbedMapper.selectIngredientsByRecipeSeq(recipe.getRecipeSeq()));
            recipe.setTags(recipeEmbedMapper.selectTagsByRecipeSeq(recipe.getRecipeSeq()));
		}
		
		// 8004 번 AI 서버로 전송
		RestClient restClient = RestClient.create();
		
		log.info("요청 URL = {}", aiServerUrl + "/hansikmatzip/recipes/embed");
		
		return restClient.post()
				.uri(aiServerUrl + "/hansikmatzip/recipes/embed")				
				.contentType(MediaType.APPLICATION_JSON)
				.body(recipes)
                .retrieve()
                .body(String.class);
	}

	
}
=======
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
package com.spring.app.recipes.jungyj.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.spring.app.recipes.jungyj.domain.RecipeEmbedDto;
import com.spring.app.recipes.jungyj.model.RecipeEmbedMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class recipeEmbedSyncService_imple implements recipeEmbedSyncService {

	private final RecipeEmbedMapper recipeEmbedMapper;
	
	@Value("${ai.server.url}")
	private String aiServerUrl;
	
	public String syncSampleRecipes(int limit) throws Exception {

		// 공개/ 무료 레시피 기본 정보 조회
		List<RecipeEmbedDto> recipes = recipeEmbedMapper.selectPublicFreeRecipes(limit);
		
		if(recipes.isEmpty()) {
			return "적재할 공개/무료 레시피가 없습니다.";
		}
		
		// 레시피별 재료 목록 & 태그 목록 채우기
		for(RecipeEmbedDto recipe : recipes) {
			recipe.setIngredients(recipeEmbedMapper.selectIngredientsByRecipeSeq(recipe.getRecipeSeq()));
            recipe.setTags(recipeEmbedMapper.selectTagsByRecipeSeq(recipe.getRecipeSeq()));
		}
		
		// 8004 번 AI 서버로 전송
		RestClient restClient = RestClient.create();
		
		log.info("요청 URL = {}", aiServerUrl + "/hansikmatzip/recipes/embed");
		
		return restClient.post()
				.uri(aiServerUrl + "/hansikmatzip/recipes/embed")				
				.contentType(MediaType.APPLICATION_JSON)
				.body(recipes)
                .retrieve()
                .body(String.class);
	}

	
}
<<<<<<< HEAD
>>>>>>> fc0a8a4 (finalproject First commit)
=======
>>>>>>> f7dbf0d98a007588ea5b379aff00b32e709e689e
