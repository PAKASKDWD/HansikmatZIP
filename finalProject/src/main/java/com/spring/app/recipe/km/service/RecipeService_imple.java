package com.spring.app.recipe.km.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.recipe.km.domain.IngredientDTO;
import com.spring.app.recipe.km.domain.Ingredient_bundleDTO;
import com.spring.app.recipe.km.domain.RecipeDTO;
import com.spring.app.recipe.km.model.RecipeDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipeService_imple implements RecipeService {

    private final RecipeDAO recipeDao;

    @Override
    @Transactional
    public int recipeRegister(RecipeDTO recipeDto) {
        
        // 1. 레시피 테이블 등록
        int n1 = recipeDao.insertRecipe(recipeDto);

        // 레시피 등록 실패 시 롤백
        if (n1 == 0) {
            throw new RuntimeException("레시피 등록 실패");
        }


        // 2. 태그 등록
        int n2 = 1;

        if (recipeDto.getTagList() != null
            && !recipeDto.getTagList().isEmpty()) {

            n2 = recipeDao.insertTag(recipeDto);
        }


        // 3. 요리 순서 테이블 등록
        int n3 = 1;

        if (recipeDto.getCookOrderList() != null
            && !recipeDto.getCookOrderList().isEmpty()) {

            n3 = recipeDao.insertCookOrder(recipeDto);
        }


        // 4. 요리 재료 등록
        int n4 = 1;

        if (recipeDto.getIngredientBundleList() != null
            && !recipeDto.getIngredientBundleList().isEmpty()) {

            for (Ingredient_bundleDTO bundle
                    : recipeDto.getIngredientBundleList()) {

                // 레시피 FK 설정
                bundle.setFk_recipeseq(recipeDto.getRecipeseq());

                // 재료 꾸러미 INSERT
                n4 *= recipeDao.insertIngredientBundle(bundle);

                if (n4 == 0) {
                    throw new RuntimeException("재료 꾸러미 등록 실패");
                }

                // 재료 리스트가 존재할 경우에만 INSERT
                if (bundle.getIngredientDTOList() != null
                    && !bundle.getIngredientDTOList().isEmpty()) {

                    for (IngredientDTO ingredient
                            : bundle.getIngredientDTOList()) {

                        // 재료 꾸러미 FK 설정
                        ingredient.setFk_ingredient_bundleseq(
                            bundle.getIngredient_bundleseq()
                        );

                        // 재료 INSERT
                        n4 *= recipeDao.insertIngredient(ingredient);

                        if (n4 == 0) {
                            throw new RuntimeException("재료 등록 실패");
                        }
                    }
                }
            }
        }


        // 5. 요리 완성 사진 등록
        int n5 = 1;

        if (recipeDto.getFinishedImageList() != null
            && !recipeDto.getFinishedImageList().isEmpty()) {

            n5 = recipeDao.insertFinishedImage(recipeDto);
        }

        // 6. INSERT 실패 시 전체 롤백
        if (n1 == 0 || n2 == 0 || n3 == 0
            || n4 == 0 || n5 == 0) {

            throw new RuntimeException("레시피 등록 중 오류 발생");
        }

        return 1;
    }
}