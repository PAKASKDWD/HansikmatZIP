package com.spring.app.search.kimkc.service;

import static com.spring.app.kimkc.entity.QKKCUser.kKCUser;
import static com.spring.app.kimkc.entity.QRecipe.recipe;
import static com.spring.app.kimkc.entity.QRecipeTag.recipeTag;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.querydsl.core.types.OrderSpecifier;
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
	public Page<Recipe> getPageRecipes(int currentShowPageNo_int, int sizePerPage, String keyword, String cf_sort) {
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
		
		
		// 정렬 조건 (최신순 / 조회순)
		OrderSpecifier<?> orderSpecifier = "최신순".equals(cf_sort)
				? recipe.recipeSeq.desc()
				: recipe.rViews.desc();
		
		
		List<Recipe> result = jPAQueryFactory
		        .selectFrom(recipe)
		        .distinct()
		        .leftJoin(recipe.user, kKCUser).fetchJoin()
		        .leftJoin(recipeTag)
		            .on(recipe.recipeSeq.eq(recipeTag.fk_recipeseq))
		        .where(condition)
		        .orderBy(orderSpecifier, recipe.recipeSeq.desc()) // 조회수 동률일 때 최신순 보조 정렬
		        .offset(pageable.getOffset())   // 시작 위치
		        .limit(pageable.getPageSize())  // 가져올 개수 (4개)
		        .fetch();
		
	
		
		Long total = jPAQueryFactory
		        .select(recipe.recipeSeq.countDistinct()) // SELECT COUNT(DISTINCT r.recipeseq)
		        .from(recipe)
		        .leftJoin(recipeTag)
		            .on(recipe.recipeSeq.eq(recipeTag.fk_recipeseq))
		        .where(condition)
		        .fetchOne();
		
		
		page = new PageImpl<>(result, pageable, total != null ? total : 0);
		
		return page;
		
	}

}
