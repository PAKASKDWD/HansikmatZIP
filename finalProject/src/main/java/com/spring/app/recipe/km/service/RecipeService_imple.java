package com.spring.app.recipe.km.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.recipe.km.domain.IngredientDTO;
import com.spring.app.recipe.km.domain.Ingredient_bundleDTO;
import com.spring.app.recipe.km.domain.RecipeDTO;
import com.spring.app.recipe.km.domain.Recipe_tagDTO;
import com.spring.app.recipe.km.model.RecipeDAO;

import lombok.RequiredArgsConstructor;

//==== Service 선언 ==== //
//트랜잭션 처리를 담당하는 곳, 업무를 처리하는 곳, 비지니스(Business)단

@Service
@RequiredArgsConstructor
public class RecipeService_imple implements RecipeService {

	private final RecipeDAO recipeDao;

	@Override
	@Transactional
	public int recipeRegister(RecipeDTO recipeDto) {
		
		// 레시피 테이블 등록		
		int n1 = recipeDao.insertRecipe(recipeDto);

		// 태그 등록
		int n2 = recipeDao.insertTag(recipeDto);
		

		// 요리 순서 테이블 등록
		int n3 = recipeDao.insertCookOrder(recipeDto);

		// 요리재료 등록
		int n4 = 1;
		for (Ingredient_bundleDTO bundle : recipeDto.getIngredientBundleList()) {

		    // 레시피 FK 설정
		    bundle.setFk_recipeseq(recipeDto.getRecipeseq());

		    // 재료 꾸러미 INSERT
		    n4 *= recipeDao.insertIngredientBundle(bundle);

		    for (IngredientDTO ingredient : bundle.getIngredientDTOList()) {

		        // 재료 꾸러미 FK 설정
		        ingredient.setFk_ingredient_bundleseq(
		            bundle.getIngredient_bundleseq()
		        );

		        n4 *= recipeDao.insertIngredient(ingredient);
		    }
		}
		
		// 요리 완성 사진 등록
		int n5 = recipeDao.insertFinishedImage(recipeDto);
		
		

		// INSERT가 실패한 경우(0행 입력) RuntimeException을 던져야 롤백됨
//		if (n1 == 0 || n2 == 0 || n3 == 0 || n4 == 0 || n5 == 0) {
//			throw new RuntimeException("레시피 등록 중 오류 발생");
//		}

		return 1;
	}

	
	
}
