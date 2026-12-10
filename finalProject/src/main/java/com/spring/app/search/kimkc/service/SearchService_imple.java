package com.spring.app.search.kimkc.service;

import static com.spring.app.kimkc.entity.QRecipe.recipe;
import static com.spring.app.kimkc.entity.QRecipeTag.recipeTag;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.kimkc.entity.Recipe;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SearchService_imple implements SearchService {

	private final JPAQueryFactory jPAQueryFactory;
	
	@Override
	public Page<Recipe> getPageRecipes(int currentShowPageNo_int, int sizePerPage, String keyword) {
		Page<Recipe> page = Page.empty();
		
		Pageable pageable = PageRequest.of(currentShowPageNo_int-1, sizePerPage, Sort.by(Sort.Direction.DESC, "recipeseq"));
		
		// 검색 키워드가 있다면 조건절에 넣기
		BooleanExpression condition = Expressions.TRUE;
		if (keyword != null && !keyword.isBlank()) {
		    condition = condition.and(
		        recipe.rSubject.contains(keyword)
		              .or(recipeTag.tag_name.eq(keyword)) // 태그 부분 일치를 원하면 .contains(keyword)
		    );
		}
		
		return page;
		
	}

}
