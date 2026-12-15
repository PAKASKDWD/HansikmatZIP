package com.spring.app.search.kimkc.service;

import static com.spring.app.kimkc.entity.QKKCReview.kKCReview;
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
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SearchService_imple implements SearchService {

	private final JPAQueryFactory jPAQueryFactory;
	
	@Override
	@Transactional(readOnly = true)
	public Page<RecipeDTO> getPageRecipes(int currentShowPageNo_int, int sizePerPage, String keyword, String cf_sort) {
		Page<RecipeDTO> page = Page.empty();
		
		Pageable pageable = PageRequest.of(currentShowPageNo_int-1, sizePerPage, Sort.by(Sort.Direction.DESC, "recipeseq"));
		
		// 검색 키워드가 있다면 조건절에 넣기
		BooleanExpression condition = Expressions.TRUE;
		if (keyword != null && !keyword.isBlank()) {
		    condition = condition.and(
		        recipe.rSubject.contains(keyword)
		              .or(recipeTag.tag_name.eq(keyword)).and(recipe.viewCheck.eq("공개"))
		           // 태그 부분 일치를 원하면 .contains(keyword)
		    );
		}
		 
		
		// 정렬 조건 (최신순 / 조회순)
		OrderSpecifier<?> orderSpecifier = "최신순".equals(cf_sort)
				? recipe.recipeSeq.desc()
				: recipe.rViews.desc();
		
		
		// 평점 서브쿼리 (리뷰가 없으면 0.0)
	    NumberExpression<Double> avgRatingSubQuery = Expressions.numberTemplate(
	            Double.class,
	            "COALESCE(({0}), 0.0)",
	            JPAExpressions
	                .select(kKCReview.review_rating.avg())
	                .from(kKCReview)
	                .where(kKCReview.fk_recipeseq.eq(recipe.recipeSeq))
	    );
		
	    // 목록 + 작성자 + 평균 별점을 한 번에 조회 (Tuple 활용)
	    List<Tuple> tuples = jPAQueryFactory
	            .select(
	                recipe.recipeSeq,
	                recipe.rSubject,
	                kKCUser.userseq,
	                kKCUser.nickname,
	                kKCUser.profileSysfilename,
	                recipe.rImgName,
	                recipe.rViews,
	                recipe.paidCheck,
	                avgRatingSubQuery
	            )
	            .distinct()
	            .from(recipe)
	            .leftJoin(recipe.user, kKCUser)
	            .leftJoin(recipeTag)
	                .on(recipe.recipeSeq.eq(recipeTag.fk_recipeseq))
	            .where(condition)
	            .orderBy(orderSpecifier, recipe.recipeSeq.desc())
	            .offset(pageable.getOffset())
	            .limit(pageable.getPageSize())
	            .fetch();

	
	    // 5. Tuple -> RecipeDTO 변환 (소수점 첫째 자리 반올림 처리 포함)
	    List<RecipeDTO> result = tuples.stream()
	            .map(t -> {
	                Double rawAvg = t.get(avgRatingSubQuery);
	                double roundedAvg = (rawAvg != null) ? Math.round(rawAvg * 10) / 10.0 : 0.0;

	                return RecipeDTO.builder()
	                        .recipeseq(t.get(recipe.recipeSeq))
	                        .r_subject(t.get(recipe.rSubject))
	                        .fk_userseq(t.get(kKCUser.userseq))
	                        .nickname(t.get(kKCUser.nickname))
	                        .profile_sysfilename(t.get(kKCUser.profileSysfilename))
	                        .r_imgname(t.get(recipe.rImgName))
	                        .r_views(t.get(recipe.rViews))
	                        .paid_check(t.get(recipe.paidCheck))
	                        .avg_rating(roundedAvg) // RecipeDTO의 avg_rating 타입이 String이면 String.valueOf(roundedAvg)
	                        .build();
	            })
	            .toList();
	    
	    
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
