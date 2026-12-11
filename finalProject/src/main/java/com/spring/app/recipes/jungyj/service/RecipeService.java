<<<<<<< HEAD
package com.spring.app.recipes.jungyj.service;

import java.util.List;
import java.util.Map;

import com.spring.app.recipes.jungyj.domain.RecipeDto;

public interface RecipeService {
	
	// AI에게 추천 레시피를 받기 위한 메서드
	public List<Map<String, Object>> recommendRecipes(List<String> ingredients, String question);
	
	public List<Map<String, Object>> recommendRecipes(String keyword);
}
=======
package com.spring.app.recipes.jungyj.service;

import java.util.List;
import java.util.Map;

import com.spring.app.recipes.jungyj.domain.RecipeDto;

public interface RecipeService {
	
	// AI에게 추천 레시피를 받기 위한 메서드
	public List<Map<String, Object>> recommendRecipes(List<String> ingredients, String question);
	
	public List<Map<String, Object>> recommendRecipes(String keyword);
}
>>>>>>> fc0a8a4 (finalproject First commit)
