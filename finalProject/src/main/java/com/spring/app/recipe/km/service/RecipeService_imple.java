package com.spring.app.recipe.km.service;

import java.util.List;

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

    // 레시피 수정시 리스트 가져오기
	@Override
	public RecipeDTO getRecipe(Integer recipeseq) {
		
		// 1. 레시피 기본 정보
	    RecipeDTO recipeDto = recipeDao.getRecipe(recipeseq);

	    if (recipeDto == null) {
	        throw new IllegalArgumentException("존재하지 않는 레시피입니다.");
	    }

	    // 2. 재료 꾸러미 조회
	    List<Ingredient_bundleDTO> bundleList = recipeDao.getIngredientBundleList(recipeseq);

	    // 3. 꾸러미별 재료 조회
	    for (Ingredient_bundleDTO bundle : bundleList) {

	        List<IngredientDTO> ingredientList = recipeDao.getIngredientList(bundle.getIngredient_bundleseq());

	        bundle.setIngredientDTOList(ingredientList);
	    }

	    recipeDto.setIngredientBundleList(bundleList);

	    // 4. 요리 순서 조회
	    recipeDto.setCookOrderList(recipeDao.getCookOrderList(recipeseq));

	    // 5. 완성 사진 조회
	    recipeDto.setFinishedImageList(recipeDao.getFinishedImageList(recipeseq));

	    // 6. 태그 조회
	    recipeDto.setTagList(recipeDao.getTagList(recipeseq));

	    return recipeDto;
	}
	
	// 레시피 수정
	@Override
	@Transactional
	public int recipeUpdate(RecipeDTO recipeDto) {

	    Integer recipeseq = recipeDto.getRecipeseq();

	    // 1. 레시피 기본 정보 수정
	    int n1 = recipeDao.recipeUpdate(recipeDto);

	    if (n1 != 1) {
	        throw new RuntimeException("레시피 수정 실패");
	    }

	    // 2. 기존 하위 데이터 삭제
	    recipeDao.deleteIngredient(recipeseq);
	    recipeDao.deleteIngredientBundle(recipeseq);
	    recipeDao.deleteCookOrder(recipeseq);
	    recipeDao.deleteFinishedImage(recipeseq);
	    recipeDao.deleteRecipeTag(recipeseq);

	    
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