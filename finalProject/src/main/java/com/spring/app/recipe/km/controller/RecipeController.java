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
	
	// @PreAuthorize("isAuthenticated()")      // 로그인한 사람만 접근할 수 있음
	@GetMapping("recipeRegister")   
    public String recipeRegister() {
    		
		return "km/recipe/recipeRegister";
    }// end of public String recipeRegister() {
	
	// @PreAuthorize("isAuthenticated()")      // 로그인한 사람만 접근할 수 있음
	@PostMapping("recipeRegister")  
	@ResponseBody
    public Map<String,Integer> recipeRegister(RecipeDTO recipeDto,
    										  @RequestParam(name="r_orgimgname") MultipartFile multipartFile1,
    										  @RequestParam(name="cook_original_filename") List<MultipartFile> multipartFile2,
    										  @RequestParam(name="rcp_original_file_name") List<MultipartFile> multipartFile3,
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
		
		if(!multipartFile1.isEmpty()) {

			try {
				byte[] bytes = multipartFile1.getBytes();
				// 첨부파일들의 내용물을 읽어오는 것
				
				String originalFilename = multipartFile1.getOriginalFilename();
				// multipartFile.getOriginalFilename() 이 첨부파일명의 파일명(예: 강아지.png)
				
//				System.out.println("~~~ 확인용 OriginalFilename => " + originalFilename);
				// ~~~ 확인용 OriginalFilename => 쉐보레계기판.jpg
				
				// 첨부되어진 파일을 업로드 하는 것이다.
				String newFileName = fileManager.doFileUpload(bytes, originalFilename, recipeimageDir);
//				System.out.println("~~~ 확인용 newFileName => " + newFileName);
				// ~~~ 확인용 newFileName => 20261029143718_2e777e3362f34fc097507c8a725e8f8a.jpg
				
				
				// ProductDTO productDto 에 fileName 값과 orgFilename 값과 fileSize 값을 넣어주기
				recipeDto.setR_imgname(newFileName);
				// WAS(톰캣)에 저장될 파일명(2025020709291535243254235235234.png)     
				
				recipeDto.setR_orgimgname(originalFilename);
				// 게시판 페이지에서 첨부된 파일(강아지.png)을 보여줄 때 사용.
	            // 또한 사용자가 파일을 다운로드 할때 사용되어지는 파일명으로 사용.
			
			} catch (Exception e) {
				e.printStackTrace();
			}
			 
		}
		
		// 요리 순서 사진
		List<Cook_orderDTO> cookList = new ArrayList<>();

		for (int i = 0; i < cookOrderSteps.size(); i++) {

		    Cook_orderDTO cookDTO = new Cook_orderDTO();

		    cookDTO.setCook_order_step(cookOrderSteps.get(i));
		    cookDTO.setCook_description(cookDescriptions.get(i));
		    cookDTO.setOrder_tip(orderTips.get(i));

		    int totalSeconds =(Integer.parseInt(timerH.get(i)) * 3600) + (Integer.parseInt(timerM.get(i)) * 60)+ Integer.parseInt(timerS.get(i));

		    cookDTO.setTimer(totalSeconds);

		    MultipartFile multipartFile = multipartFile2.get(i);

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
		    ingredient.setQuantity(Integer.parseInt(quantities.get(i)));
		    ingredient.setUnit(units.get(i));
		    ingredient.setIng_note(ingNotes.get(i));

		    int bundleIndex = bundleIndexes.get(i);

		    bundleList.get(bundleIndex).getIngredientDTOList().add(ingredient);
		}

		recipeDto.setIngredientBundleList(bundleList);
		
		// 요리 완성 사진
		
		List<Finished_imageDTO> finishedList = new ArrayList<>();

		for (MultipartFile multipartFile : multipartFile3) {

		    if (multipartFile != null && !multipartFile.isEmpty()) {

		        try {
		            byte[] bytes = multipartFile.getBytes();

		            String originalFilename = multipartFile.getOriginalFilename();

		            String newFileName = fileManager.doFileUpload(bytes,originalFilename,rcpfinishedimageDir);

		            Finished_imageDTO finishedDTO = new Finished_imageDTO();

		            finishedDTO.setRcp_original_file_name(originalFilename);
		            finishedDTO.setRcp_stored_file_name(newFileName);

		            finishedList.add(finishedDTO);

		        } catch (Exception e) {
		            e.printStackTrace();
		        }
		    }
		}

		recipeDto.setFinishedImageList(finishedList);
		
		// 태그 
		List<String> tag_name = Arrays.stream(StringTagName.split("#"))
                .filter(tag -> !tag.isBlank())
                .toList();

		recipeDto.setTagList(tag_name);
		
		int n = service.recipeRegister(recipeDto);
    	
    	Map<String, Integer> map = new HashMap<>();
    	map.put("num", n);
    	
		return map;
    }// end of public String recipeRegister() {
	
}
