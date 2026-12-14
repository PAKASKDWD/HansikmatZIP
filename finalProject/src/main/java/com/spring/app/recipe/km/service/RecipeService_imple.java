package com.spring.app.recipe.km.service;

import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.spring.app.common.FileManager;
import com.spring.app.recipe.km.domain.Cook_orderDTO;
import com.spring.app.recipe.km.domain.Finished_imageDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.app.recipe.km.domain.IngredientDTO;
import com.spring.app.recipe.km.domain.Ingredient_bundleDTO;
import com.spring.app.recipe.km.domain.RecipeDTO;
import com.spring.app.recipe.km.model.RecipeDAO;
import lombok.RequiredArgsConstructor;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RecipeService_imple implements RecipeService {
    private final RecipeDAO recipeDao;
    private final FileManager fileManager;
    @Value("${file.recipeimage-dir}")
    private String recipeimageDir;
    @Value("${file.rcpfinishedimage-dir}")
    private String rcpfinishedimageDir;
    @Value("${file.cookorderimage-dir}")
    private String cookorderimageDir;


    // 등록 및 수정에서 공통으로 사용하는 롤백 파일 목록
    private List<Path> trackSavedFiles() {
        List<Path> savedFiles = new ArrayList<>();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    for (Path path : savedFiles) {
                        try { Files.deleteIfExists(path); }
                        catch (Exception e) {
                            System.err.println("롤백 이미지 삭제 실패: " + path);
                            e.printStackTrace();
                        }
                    }
                }
            }
        });
        return savedFiles;
    }

    @Override
    @Transactional
    public int recipeRegister(RecipeDTO recipeDto, MultipartFile multipartFile1,
            List<MultipartFile> multipartFile2, List<MultipartFile> multipartFile3) {
        List<Path> savedFiles = trackSavedFiles();
        try {
            prepareRecipeImages(recipeDto, new RecipeDTO(), multipartFile1, multipartFile2,
                    multipartFile3, null, null, null, savedFiles);
        } catch (Exception e) {
            throw new RuntimeException("이미지 저장 실패", e);
        }
        // 1. 레시피 테이블 등록
        int n1 = recipeDao.insertRecipe(recipeDto);
        if (n1 == 0) {
            throw new RuntimeException("레시피 등록 실패");
        }
        // 2. 태그 등록
        int n2 = 1;
        if (recipeDto.getTagList() != null && !recipeDto.getTagList().isEmpty()) {
            n2 = recipeDao.insertTag(recipeDto);
        }

        // 3. 요리 순서 테이블 등록
        int n3 = 1;
        if (recipeDto.getCookOrderList() != null && !recipeDto.getCookOrderList().isEmpty()) {
            n3 = recipeDao.insertCookOrder(recipeDto);
        }

        // 4. 요리 재료 등록
        int n4 = 1;
        if (recipeDto.getIngredientBundleList() != null
                && !recipeDto.getIngredientBundleList().isEmpty()) {
            for (Ingredient_bundleDTO bundle : recipeDto.getIngredientBundleList()) {
                // 레시피 FK 설정
                bundle.setFk_recipeseq(recipeDto.getRecipeseq());
                // 재료 꾸러미 INSERT
                n4 *= recipeDao.insertIngredientBundle(bundle);
                if (n4 == 0) {
                    throw new RuntimeException("재료 꾸러미 등록 실패");
                }
                if (bundle.getIngredientDTOList() != null
                        && !bundle.getIngredientDTOList().isEmpty()) {
                    for (IngredientDTO ingredient : bundle.getIngredientDTOList()) {
                        // 재료 꾸러미 FK 설정
                        ingredient.setFk_ingredient_bundleseq(bundle.getIngredient_bundleseq());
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
        if (recipeDto.getFinishedImageList() != null && !recipeDto.getFinishedImageList().isEmpty()) {
            n5 = recipeDao.insertFinishedImage(recipeDto);
        }

        // 6. INSERT 실패 시 전체 롤백
        if (n1 == 0 || n2 == 0 || n3 == 0 || n4 == 0 || n5 == 0) {
            throw new RuntimeException("레시피 등록 중 오류 발생");
        }

        return 1;
    }

    @Override
    public RecipeDTO getRecipe(Integer recipeseq) {
        RecipeDTO recipeDto = recipeDao.getRecipe(recipeseq);
        if (recipeDto == null) {
            throw new IllegalArgumentException("존재하지 않는 레시피입니다.");
        }
        List<Ingredient_bundleDTO> bundleList = recipeDao.getIngredientBundleList(recipeseq);
        for (Ingredient_bundleDTO bundle : bundleList) {
            bundle.setIngredientDTOList(recipeDao.getIngredientList(bundle.getIngredient_bundleseq()));
        }
        recipeDto.setIngredientBundleList(bundleList);
        recipeDto.setCookOrderList(recipeDao.getCookOrderList(recipeseq));
        recipeDto.setFinishedImageList(recipeDao.getFinishedImageList(recipeseq));
        recipeDto.setTagList(recipeDao.getTagList(recipeseq));
        return recipeDto;
    }

    @Override
    @Transactional
    public int recipeUpdate(RecipeDTO recipeDto, MultipartFile multipartFile1,
            List<MultipartFile> multipartFile2, List<MultipartFile> multipartFile3,
            String oldRecipeImage, List<String> oldCookImages, List<String> oldFinishedImages) {
        Integer recipeseq = recipeDto.getRecipeseq();
        RecipeDTO old = getRecipe(recipeseq);
        if (recipeDto.getFk_userseq() == null || !Objects.equals(old.getFk_userseq(), recipeDto.getFk_userseq())) {
            throw new IllegalArgumentException("수정 권한 없음");
        }
        List<Path> savedFiles = trackSavedFiles();
        try {
            prepareRecipeImages(recipeDto, old, multipartFile1, multipartFile2,
                    multipartFile3, oldRecipeImage, oldCookImages, oldFinishedImages, savedFiles);
        } catch (Exception e) {
            throw new RuntimeException("수정 이미지 처리 실패", e);
        }
        // 1. 레시피 기본 정보 수정
        int n1 = recipeDao.recipeUpdate(recipeDto);
        if (n1 != 1) {
            throw new RuntimeException("레시피 수정 실패");
        }
        // 기존 하위 데이터 삭제
        recipeDao.deleteIngredient(recipeseq);
        recipeDao.deleteIngredientBundle(recipeseq);
        recipeDao.deleteCookOrder(recipeseq);
        recipeDao.deleteFinishedImage(recipeseq);
        recipeDao.deleteRecipeTag(recipeseq);
        // 2. 태그 등록
        int n2 = 1;
        if (recipeDto.getTagList() != null && !recipeDto.getTagList().isEmpty()) {
            n2 = recipeDao.insertTag(recipeDto);
        }

        // 3. 요리 순서 테이블 등록
        int n3 = 1;
        if (recipeDto.getCookOrderList() != null && !recipeDto.getCookOrderList().isEmpty()) {
            n3 = recipeDao.insertCookOrder(recipeDto);
        }

        // 4. 요리 재료 등록
        int n4 = 1;
        if (recipeDto.getIngredientBundleList() != null
                && !recipeDto.getIngredientBundleList().isEmpty()) {
            for (Ingredient_bundleDTO bundle : recipeDto.getIngredientBundleList()) {
                // 레시피 FK 설정
                bundle.setFk_recipeseq(recipeDto.getRecipeseq());
                // 재료 꾸러미 INSERT
                n4 *= recipeDao.insertIngredientBundle(bundle);
                if (n4 == 0) {
                    throw new RuntimeException("재료 꾸러미 등록 실패");
                }
                if (bundle.getIngredientDTOList() != null
                        && !bundle.getIngredientDTOList().isEmpty()) {
                    for (IngredientDTO ingredient : bundle.getIngredientDTOList()) {
                        // 재료 꾸러미 FK 설정
                        ingredient.setFk_ingredient_bundleseq(bundle.getIngredient_bundleseq());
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
        if (recipeDto.getFinishedImageList() != null && !recipeDto.getFinishedImageList().isEmpty()) {
            n5 = recipeDao.insertFinishedImage(recipeDto);
        }

        // 6. INSERT 실패 시 전체 롤백
        if (n1 == 0 || n2 == 0 || n3 == 0 || n4 == 0 || n5 == 0) {
            throw new RuntimeException("레시피 수정 중 오류 발생");
        }

        // 기존 파일은 공유 여부를 확인할 수 없으므로 물리 삭제하지 않음.
        return 1;
    }

    // 이미지 저장시 롤백부분인데 AI 힘좀 빌림
    private String saveImage(MultipartFile file, String directory,
                             List<Path> savedFiles) throws Exception {
        String name = fileManager.doFileUpload(file.getBytes(),
                           file.getOriginalFilename(), directory);
        if (name == null || name.isBlank()) {
            throw new RuntimeException("이미지 저장 실패");
        }
        savedFiles.add(Path.of(directory, name));
        return name;
    }

    private <T> T imageAt(List<T> list, int i) {
        return list != null && i < list.size() ? list.get(i) : null;
    }
    private boolean hasImageName(String name) {
        return name != null && !name.isBlank();
    }
    private void prepareRecipeImages(RecipeDTO dto, RecipeDTO old,
            MultipartFile main, List<MultipartFile> steps, List<MultipartFile> finished,
            String oldMain, List<String> oldSteps, List<String> oldFinished,
            List<Path> savedFiles) throws Exception {
        dto.setR_imgname(null);
        dto.setR_orgimgname(null);
        if (main != null && !main.isEmpty()) {
            dto.setR_imgname(saveImage(main, recipeimageDir, savedFiles));
            dto.setR_orgimgname(main.getOriginalFilename());
        } else if (hasImageName(oldMain)) {
            if (!oldMain.equals(old.getR_imgname())) throw new IllegalArgumentException("잘못된 대표 이미지");
            dto.setR_imgname(old.getR_imgname());
            dto.setR_orgimgname(old.getR_orgimgname());
        }
        List<Cook_orderDTO> cooks = dto.getCookOrderList();
        if (cooks != null) for (int i = 0; i < cooks.size(); i++) {
            Cook_orderDTO cook = cooks.get(i);
            MultipartFile file = imageAt(steps, i);
            String name = imageAt(oldSteps, i);
            cook.setCook_stored_filename(null);
            cook.setCook_original_filename(null);
            if (file != null && !file.isEmpty()) {
                cook.setCook_stored_filename(saveImage(file, cookorderimageDir, savedFiles));
                cook.setCook_original_filename(file.getOriginalFilename());
            } else if (hasImageName(name)) {
                if (old.getCookOrderList() == null) throw new IllegalArgumentException("잘못된 요리 이미지");
                Cook_orderDTO previous = old.getCookOrderList().stream()
                    .filter(c -> name.equals(c.getCook_stored_filename())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("잘못된 요리 이미지"));
                cook.setCook_stored_filename(previous.getCook_stored_filename());
                cook.setCook_original_filename(previous.getCook_original_filename());
            }
        }
        List<Finished_imageDTO> result = new ArrayList<>();
        int count = Math.max(finished == null ? 0 : finished.size(), oldFinished == null ? 0 : oldFinished.size());
        for (int i = 0; i < count; i++) {
            MultipartFile file = imageAt(finished, i);
            String name = imageAt(oldFinished, i);
            Finished_imageDTO photo = new Finished_imageDTO();
            if (file != null && !file.isEmpty()) {
                photo.setRcp_stored_file_name(saveImage(file, rcpfinishedimageDir, savedFiles));
                photo.setRcp_original_file_name(file.getOriginalFilename());
            } else if (hasImageName(name)) {
                if (old.getFinishedImageList() == null) throw new IllegalArgumentException("잘못된 완성 이미지");
                Finished_imageDTO previous = old.getFinishedImageList().stream()
                    .filter(f -> name.equals(f.getRcp_stored_file_name())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("잘못된 완성 이미지"));
                photo.setRcp_stored_file_name(previous.getRcp_stored_file_name());
                photo.setRcp_original_file_name(previous.getRcp_original_file_name());
            } else continue;
            result.add(photo);
        }
        dto.setFinishedImageList(result);
    }
}
