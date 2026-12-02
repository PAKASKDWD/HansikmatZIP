package com.spring.app.recipe.km.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.spring.app.common.FileManager;
import com.spring.app.recipe.km.domain.Cook_orderDTO;
import com.spring.app.recipe.km.domain.Finished_imageDTO;
import com.spring.app.recipe.km.domain.IngredientDTO;
import com.spring.app.recipe.km.domain.Ingredient_bundleDTO;
import com.spring.app.recipe.km.domain.RecipeDTO;
import com.spring.app.recipe.km.service.RecipeService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/km/recipe/")
public class RecipeController {

	private final RecipeService service;
	
	// === 파일업로드 및 파일다운로드를 해주는 FileManager 클래스 의존객체 주입하기(DI : Dependency Injection) === 
	private final FileManager fileManager;
	
	@Value("${file.recipeimage-dir}")
	private String recipeimageDir;
	
	@Value("${file.rcpfinishedimage-dir}")
	private String rcpfinishedimageDir; 
	
	@Value("${file.cookorderimage-dir}")
	private String cookorderimageDir; 
	
	private int parseTimer(String value) {
	    if (value == null || value.isBlank()) {
	        return 0;
	    }

	    return Integer.parseInt(value.trim());
	}
	
	// @PreAuthorize("isAuthenticated()")      // 로그인한 사람만 접근할 수 있음
	@GetMapping("recipeRegister")   
    public String recipeRegister() {
    		
		return "km/recipe/recipeRegister";
    }// end of public String recipeRegister() {
	
	// @PreAuthorize("isAuthenticated()")      // 로그인한 사람만 접근할 수 있음
	@PostMapping("recipeRegister")  
	@ResponseBody
    public Map<String,Integer> recipeRegister(RecipeDTO recipeDto,
    										  @RequestParam(name="r_orgimgname", required=false) MultipartFile multipartFile1,
    										  @RequestParam(name="cook_original_filename", required=false) List<MultipartFile> multipartFile2,
    										  @RequestParam(name="rcp_original_file_name", required=false) List<MultipartFile> multipartFile3,
    										  @RequestParam("cook_order_step") List<Integer> cookOrderSteps,
    										  @RequestParam("cook_description") List<String> cookDescriptions,
    										  @RequestParam("order_tip") List<String> orderTips,
    										  @RequestParam("timerh") List<String> timerH,
    										  @RequestParam("timerm") List<String> timerM,
    										  @RequestParam("timers") List<String> timerS,
    										  @RequestParam("ingredient_bundle_name") List<String> bundleNames,
    										  @RequestParam("ingredient_bundle_order") List<Integer> bundleOrders,
    										  @RequestParam("ingredient_name") List<String> ingredientNames,
    										  @RequestParam("quantity") List<String> quantities,
    										  @RequestParam("unit") List<String> units,
    										  @RequestParam("ing_note") List<String> ingNotes,
    										  @RequestParam("bundle_index") List<Integer> bundleIndexes,
    										  @RequestParam("tag_name") String StringTagName) {


		if (multipartFile1 != null && !multipartFile1.isEmpty()) {
		    try {
		        byte[] bytes = multipartFile1.getBytes();

		        String originalFilename = multipartFile1.getOriginalFilename();

		        String newFileName = fileManager.doFileUpload(
		            bytes,
		            originalFilename,
		            recipeimageDir
		        );

		        recipeDto.setR_imgname(newFileName);
		        recipeDto.setR_orgimgname(originalFilename);

		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}
		
		// 요리 순서 사진
		List<Cook_orderDTO> cookList = new ArrayList<>();

		for (int i = 0; i < cookOrderSteps.size(); i++) {

		    Cook_orderDTO cookDTO = new Cook_orderDTO();

		    // 요리 순서
		    cookDTO.setCook_order_step(
		        cookOrderSteps.get(i) == null ? 0 : cookOrderSteps.get(i)
		    );

		    // 요리 설명 기본값 처리
		    String description = cookDescriptions.get(i);

		    cookDTO.setCook_description(
		        description == null || description.trim().isEmpty()
		            ? " "
		            : description
		    );

		    // 요리 팁 기본값 처리
		    String tip = orderTips.get(i);

		    cookDTO.setOrder_tip(
		        tip == null || tip.trim().isEmpty()
		            ? " "
		            : tip
		    );

		    // 타이머
		    int h = parseTimer(timerH.get(i));
		    int m = parseTimer(timerM.get(i));
		    int s = parseTimer(timerS.get(i));

		    int totalSeconds = h * 3600 + m * 60 + s;

		    cookDTO.setTimer(totalSeconds);

		    // 요리 사진
		    MultipartFile multipartFile = null;

		    if (multipartFile2 != null && i < multipartFile2.size()) {
		        multipartFile = multipartFile2.get(i);
		    }

		    if (multipartFile != null && !multipartFile.isEmpty()) {

		        try {
		            byte[] bytes = multipartFile.getBytes();

		            String originalFilename = multipartFile.getOriginalFilename();

		            String newFileName = fileManager.doFileUpload(
		                bytes,
		                originalFilename,
		                cookorderimageDir
		            );

		            cookDTO.setCook_original_filename(originalFilename);
		            cookDTO.setCook_stored_filename(newFileName);

		        } catch (Exception e) {
		            e.printStackTrace();
		        }

		    } else {
		        cookDTO.setCook_original_filename(" ");
		        cookDTO.setCook_stored_filename(" ");
		    }

		    cookList.add(cookDTO);
		}

		recipeDto.setCookOrderList(cookList);
		
		// 재료 DTO 저장
		List<Ingredient_bundleDTO> bundleList = new ArrayList<>();

		for (int i = 0; i < bundleNames.size(); i++) {

		    Ingredient_bundleDTO bundle = new Ingredient_bundleDTO();

		    bundle.setIngredient_bundle_name(bundleNames.get(i));
		    bundle.setIngredient_bundle_order(bundleOrders.get(i));

		    bundle.setIngredientDTOList(new ArrayList<>());

		    bundleList.add(bundle);
		}

		for (int i = 0; i < ingredientNames.size(); i++) {

		    IngredientDTO ingredient = new IngredientDTO();

		    ingredient.setIngredient_name(ingredientNames.get(i));
		    String quantity = quantities.get(i);

		    ingredient.setQuantity(
		        quantity == null || quantity.isBlank()
		            ? 0
		            : Integer.parseInt(quantity.trim())
		    );
		    ingredient.setUnit(units.get(i));
		    ingredient.setIng_note(ingNotes.get(i));

		    int bundleIndex = bundleIndexes.get(i);

		    bundleList.get(bundleIndex).getIngredientDTOList().add(ingredient);
		}

		recipeDto.setIngredientBundleList(bundleList);
		
		// 요리 완성 사진
		
		List<Finished_imageDTO> finishedList = new ArrayList<>();

		if (multipartFile3 != null) {

		    for (MultipartFile multipartFile : multipartFile3) {

		        if (multipartFile != null && !multipartFile.isEmpty()) {

		            try {
		                byte[] bytes = multipartFile.getBytes();

		                String originalFilename = multipartFile.getOriginalFilename();

		                String newFileName = fileManager.doFileUpload(
		                    bytes,
		                    originalFilename,
		                    rcpfinishedimageDir
		                );

		                Finished_imageDTO finishedDTO = new Finished_imageDTO();

		                finishedDTO.setRcp_original_file_name(originalFilename);
		                finishedDTO.setRcp_stored_file_name(newFileName);

		                finishedList.add(finishedDTO);

		            } catch (Exception e) {
		                e.printStackTrace();
		            }
		        }
		    }
		}

		recipeDto.setFinishedImageList(finishedList);
		
		List<String> tag_name = new ArrayList<>();

		if (StringTagName != null && !StringTagName.isBlank()) {
		    tag_name = Arrays.stream(StringTagName.split("#"))
		            .map(String::trim)
		            .filter(tag -> !tag.isBlank())
		            .toList();
		}

		// 태그가 없으면 공백 하나 저장
		if (tag_name.isEmpty()) {
		    tag_name.add(" ");
		}

		recipeDto.setTagList(tag_name);
		
		int n = service.recipeRegister(recipeDto);
    	
    	Map<String, Integer> map = new HashMap<>();
    	map.put("num", n);
    	
		return map;
    }// end of public String recipeRegister() {
	
}
