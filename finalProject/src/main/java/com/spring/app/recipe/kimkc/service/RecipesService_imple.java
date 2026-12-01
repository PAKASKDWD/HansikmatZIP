package com.spring.app.recipe.kimkc.service;

import static com.spring.app.kimkc.entity.QRecipe.recipe;

import java.util.List;

import org.springframework.stereotype.Service;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.classify.kimkc.domain.CookOrderDTO;
import com.spring.app.classify.kimkc.domain.FinishedImageDTO;
import com.spring.app.classify.kimkc.domain.RecipeDTO;
import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.recipe.kimkc.model.RecipesDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipesService_imple implements RecipesService{
	
	private final JPAQueryFactory jPAQueryFactory;
	private final RecipesDAO recipesDao;
	
	@Override
	// 이벤트 정보 가져오기
	public RecipeDTO getRecipeDetail(String eventseq) {
		// TODO Auto-generated method stub
		
		BooleanExpression condition = Expressions.TRUE;
		condition = condition.and(recipe.recipeSeq.eq(Long.parseLong(eventseq)));
		
		Recipe rcp = jPAQueryFactory
				.selectFrom(recipe)
				.where(condition)
				.fetchOne();
		
		return RecipeDTO.builder()
				.recipeseq(rcp.getRecipeSeq())
				.fk_userseq(rcp.getUser().getUserseq())
				.r_subject(rcp.getRSubject())
				.r_imgname(rcp.getRImgName())
				.r_intro(rcp.getRIntro())
				.r_url(rcp.getRUrl())
				.r_time(rcp.getRTime())
				.r_level(rcp.getRLevel())
				.people(rcp.getPeople())
				.paid_check(rcp.getPaidCheck())
				.tip_caution(rcp.getTipCaution())
				.r_views(rcp.getRViews())
				.ai_review(rcp.getAiReview())
				.ai_totalcalorie(rcp.getAiTotalCalorie())
				.r_writedate(rcp.getRWriteDate())
				.situation_ca(rcp.getSituationCa())
				.type_ca(rcp.getTypeCa())
				.main_ca(rcp.getMainCa())
				.recipe_ca(rcp.getRecipeCa())
				.view_check(rcp.getViewCheck())
				.nickname(rcp.getUser().getNickname())
				.profile_sysfilename(rcp.getUser().getProfileSysfilename())
				.summary(rcp.getUser().getSummary())
				.build();
			
	}
	
	
	// ========================================================================================================================
	
	// 레시피 완성 사진 갖고오기
	@Override
	public List<FinishedImageDTO> getFinishedImgList(String eventseq) {
		List<FinishedImageDTO> finishedImgList = recipesDao.getFinishedImgList(eventseq);
		return finishedImgList;
	}

	
	// ========================================================================================================================

	// 레시피 요리순서 갖고오기
	@Override
	public List<CookOrderDTO> getCookOrderList(String eventseq) {
		List<CookOrderDTO> cookOrderList = recipesDao.getCookOrderList(eventseq);
		return cookOrderList;
	}

}
