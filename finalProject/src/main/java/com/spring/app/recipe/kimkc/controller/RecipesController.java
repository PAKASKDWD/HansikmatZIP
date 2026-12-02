package com.spring.app.recipe.kimkc.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;
import com.spring.app.recipe.kimkc.service.RecipesService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping(value="/kimkc/recipe/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class RecipesController {

	private final RecipesService recipesService;
	
	
	
	@GetMapping("test/{recipeseq}")
	public String test(Model model,
						@PathVariable("recipeseq") String recipeseq,
						@AuthenticationPrincipal CustomUserDetails_kth loginuser
						) {
		
		if(recipeseq == null || "".equals(recipeseq)) {
			recipeseq = "42"; // 테스트용
		}
		
		// 레시피 정보 갖고오기
		RecipeDTO recipe = recipesService.getRecipeDetail(recipeseq);
		
		// 레시피 완성 사진 갖고오기
		List<FinishedImageDTO> finishedImgList = recipesService.getFinishedImgList(recipeseq);
		
		// 레시피 요리 순서 갖고오기
		List<CookOrderDTO> cookOrderList = recipesService.getCookOrderList(recipeseq);
		
		// 재료묶음 및 재료 갖고오기
		List<IngredientBundleDTO> ingredientBundleList = recipesService.getIngredientBundleList(recipeseq);
		
		// 레시피 태그 갖고오기
		List<RecipeTagDTO> tagList = recipesService.getTagList(recipeseq);
		
		// 레시피 댓글 목록 갖고오기
		List<RecipeCommentDTO> commentList = recipesService.getCommentList(recipeseq);
		model.addAttribute("commentCount", commentList.size()); // 댓글 수
		
		// 레시피 리뷰 목록 갖고오기
		List<RecipeReviewDTO> reviewList = recipesService.getReviewList(recipeseq);
		model.addAttribute("reviewCount", reviewList.size()); // 댓글 수
	
		// 레시피 스크랩 수 갖고오기
		Long scrapCount = recipesService.getScrapCount(recipeseq);
		
		// 로그인한 유저가 작성자를 팔로우 중인지 검사하기
		boolean isFollowing = false;
		
		// 스크랩 여부는 생각좀 해봐야 함
		// 로그인 시에만 레시피를 열람할 것인지, 아니면 비로그인 시에도 열람 가능한지
		boolean isScrapped = false;
		
		
		
		model.addAttribute("recipe", recipe);
		model.addAttribute("finishedImgList", finishedImgList);
		model.addAttribute("cookOrderList", cookOrderList);
		model.addAttribute("ingredientBundleList", ingredientBundleList);
		model.addAttribute("tagList", tagList);
		model.addAttribute("commentList", commentList);
		model.addAttribute("reviewList", reviewList);
		model.addAttribute("scrapCount", scrapCount);
		
		model.addAttribute("isFollowing", isFollowing);
		model.addAttribute("isScrapped", isScrapped);
		
		return "recipe/kimkc/recipe_detail";
	}
	
	
	
	// =============================================================================================
	
	// 댓글 목록 갖고오기(Ajax)
	@GetMapping("comments")
	@ResponseBody
	public List<RecipeCommentDTO> getComments(@RequestParam(name="recipeseq")String recipeseq) {
		recipeseq = "42";
		return recipesService.getCommentList(recipeseq);
	}
	
	
	
	
}
