package com.spring.app.recipe.km.domain;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class RecipeDTO {

	private Integer recipeseq;             
	private Integer fk_userseq;  
	private String r_subject;
	private String r_orgimgname;
	private String r_imgname;
	private String r_intro;
	private String r_url;
	private String r_time;
	private String r_level;
	private String people;
	private String paid_check; 
	private String tip_caution; 
	private Integer r_views; 
	private String ai_review; 
	private Integer ai_totalcalorie;
	private LocalDate r_writedate;
	private String situation_ca;
	private String type_ca; 
	private String main_ca;
	private String recipe_ca; 
	private String view_check;
	
	// 태그
    private List<String> tagList;

    // 재료 꾸러미
    private List<Ingredient_bundleDTO> ingredientBundleList;
    
	// 레시피 요리순서 사진
	private List<Cook_orderDTO> cookOrderList;
	
	// 레시피 완성 사진
	private List<Finished_imageDTO> finishedImageList;
	
}
