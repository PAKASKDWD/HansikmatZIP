package com.spring.app.recipe.km.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.spring.app.recipe.km.domain.RecipeDTO;

public interface RecipeService {
	
	// 레시피 등록
    int recipeRegister(
            RecipeDTO recipeDto,
            MultipartFile multipartFile1,
            List<MultipartFile> multipartFile2,
            List<MultipartFile> multipartFile3
    );

    // 레시피 수정 목록 가져오기
    RecipeDTO getRecipe(Integer recipeseq);

    // 레시피 수정
    int recipeUpdate(
            RecipeDTO recipeDto,
            MultipartFile multipartFile1,
            List<MultipartFile> multipartFile2,
            List<MultipartFile> multipartFile3,
            String oldRecipeImage,
            List<String> oldCookImages,
            List<String> oldFinishedImages
    );


}
