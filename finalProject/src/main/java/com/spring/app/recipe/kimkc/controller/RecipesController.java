package com.spring.app.recipe.kimkc.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.app.classify.kimkc.domain.CookOrderDTO;
import com.spring.app.classify.kimkc.domain.FinishedImageDTO;
import com.spring.app.classify.kimkc.domain.RecipeDTO;
import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.recipe.kimkc.service.RecipesService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(value="/kimkc/recipe/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class RecipesController {

	private final RecipesService recipesService;
	
	@GetMapping("test/{eventseq}")
	public String test(Model model,
						@PathVariable("eventseq") String eventseq,
						@AuthenticationPrincipal CustomUserDetails_kth loginuser
						) {
		
		if(eventseq == null || "".equals(eventseq)) {
			eventseq = "";
		}
		
		// 레시피 정보 갖고오기
		RecipeDTO recipe = recipesService.getRecipeDetail(eventseq);
		
		// 레시피 완성 사진 갖고오기
		List<FinishedImageDTO> finishedImgList = recipesService.getFinishedImgList(eventseq);
		
		// 레시피 요리 순서 갖고오기
		List<CookOrderDTO> cookOrderList = recipesService.getCookOrderList(eventseq);
		
		// 재료묶음 및 재료 갖고오기
		
		
		// 레시피 태그 갖고오기
		
		
		// 레시피 댓글 목록 갖고오기
		
		
		// 레시피 리뷰 목록 갖고오기
		
	
		
		
		
		return "recipe/kimkc/recipe_detail";
	}
	
}
