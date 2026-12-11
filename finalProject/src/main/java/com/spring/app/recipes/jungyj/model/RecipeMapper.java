<<<<<<< HEAD
package com.spring.app.recipes.jungyj.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.spring.app.recipes.jungyj.domain.RecipeDto;


@Mapper
public interface RecipeMapper {
	
	public RecipeDto findById(@Param("rcp_seq") String rcp_seq);
	
	// LIMIT : PostgreSQL 에서 SELECT 조회 결과의 최대 행(row) 개수를 제한하는 구문
	public List<Map<String, Object>> findBySimilarRecipes( 
		       @Param("embedding") String embedding, @Param("limit") int limit);
}
=======
package com.spring.app.recipes.jungyj.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.spring.app.recipes.jungyj.domain.RecipeDto;


@Mapper
public interface RecipeMapper {
	
	public RecipeDto findById(@Param("rcp_seq") String rcp_seq);
	
	// LIMIT : PostgreSQL 에서 SELECT 조회 결과의 최대 행(row) 개수를 제한하는 구문
	public List<Map<String, Object>> findBySimilarRecipes( 
		       @Param("embedding") String embedding, @Param("limit") int limit);
}
>>>>>>> fc0a8a4 (finalproject First commit)
