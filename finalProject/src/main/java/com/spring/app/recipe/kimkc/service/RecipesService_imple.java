package com.spring.app.recipe.kimkc.service;

import static com.spring.app.kimkc.entity.QRecipe.recipe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;
import com.spring.app.recipe.kimkc.domain.ScrapFolderDTO;
import com.spring.app.recipe.kimkc.model.RecipesDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipesService_imple implements RecipesService{
	
	private final JPAQueryFactory jPAQueryFactory;
	private final RecipesDAO recipesDao;
	
	@Override
	@Transactional(readOnly = true)
	// 이벤트 정보 가져오기
	public RecipeDTO getRecipeDetail(String recipeseq) {
		// TODO Auto-generated method stub
		
		BooleanExpression condition = Expressions.TRUE;
		condition = condition.and(recipe.recipeSeq.eq(Long.parseLong(recipeseq)));
		
		Recipe rcp = jPAQueryFactory
				.selectFrom(recipe)
				.where(condition)
				.fetchOne();
		
		// 리뷰 평점 구하기
		Double avg_rating = recipesDao.getAvgRating(recipeseq);
		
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
				.avg_rating(avg_rating)
				.build();
			
	}
	
	
	// ========================================================================================================================
	
	// 멤버십 활성화 여부 갖고오기
	@Override
	public boolean isMembershipActive(long userseq) {
		int n = recipesDao.isMembershipActive(userseq);
		return n == 1 ? true : false;
	}
	
	
	// ========================================================================================================================
	
	// 조회수 증가 시키기
	@Override
	public void increaseViewCount(String recipeseq) {
		recipesDao.increaseViewCount(recipeseq);
		
	}
	
	// ========================================================================================================================
	
	// 레시피 완성 사진 갖고오기
	@Override
	public List<FinishedImageDTO> getFinishedImgList(String recipeseq) {
		List<FinishedImageDTO> finishedImgList = recipesDao.getFinishedImgList(recipeseq);
		return finishedImgList;
	}

	
	// ========================================================================================================================

	// 레시피 요리순서 갖고오기
	@Override
	public List<CookOrderDTO> getCookOrderList(String recipeseq) {
		List<CookOrderDTO> cookOrderList = recipesDao.getCookOrderList(recipeseq);
		return cookOrderList;
	}

	// ========================================================================================================================
	
	// 재료 묶음 및 재료 갖고오기
	@Override
	public List<IngredientBundleDTO> getIngredientBundleList(String recipeseq) {
		List<IngredientBundleDTO> ingredientBundleList = recipesDao.getIngredientBundleList(recipeseq);
		return ingredientBundleList;
	}

	// ========================================================================================================================
	
	// 레시피 태그 갖고오기
	@Override
	public List<RecipeTagDTO> getTagList(String recipeseq) {
		List<RecipeTagDTO> tagList = recipesDao.getTagList(recipeseq);
		return tagList;
	}

	// ========================================================================================================================
	
	// 레시피 댓글 목록 갖고오기
	@Override
	public List<RecipeCommentDTO> getCommentList(String recipeseq) {
		List<RecipeCommentDTO> commentList = recipesDao.getCommentList(recipeseq);
		return commentList;
	}

	// ========================================================================================================================

	// 레시피 리뷰 목록 갖고오기
	@Override
	public List<RecipeReviewDTO> getReviewList(String recipeseq) {
		List<RecipeReviewDTO> reviewList = recipesDao.getReviewList(recipeseq);
		return reviewList;
	}

	// ========================================================================================================================
	
	// 레시피 스크랩 수 갖고오기
	@Override
	public Long getScrapCount(String recipeseq) {
		Long scrapCount = recipesDao.getScrapCount(recipeseq);
		return scrapCount;
	}

	// ========================================================================================================================
	
	// 레시피 노트 갖고오기
	@Override
	public String getNoteContent(Map<String, String> paraMap) {
		String noteContent = recipesDao.getNoteContent(paraMap);
		return noteContent;
	}

	// ========================================================================================================================
	
	// 레시피 노트 수정/작성 하기
	@Override
	public int writeNote(Map<String, String> paraMap) {
		// 기존에 작성된 노트가 있는지 검사
		int n = recipesDao.isNoteWrited(paraMap);
		
		if(n > 0)
			return recipesDao.updateNote(paraMap);
		else
			return recipesDao.writeNote(paraMap);
			
	}

	
	
	
	
	
	
	
	
	
	// ========================================================================================================================
	
	// 내 스크랩 폴더 목록 조회
	@Override
	public List<ScrapFolderDTO> getScrapFolderList(Map<String, String> paraMap) {
		List<ScrapFolderDTO> folderList = recipesDao.getScrapFolderList(paraMap);
		return folderList;
	}


	// 스크랩 폴더에 레시피 담기 / 빼기
	@Override
	public String toggleRecipeScrap(Map<String, String> paraMap) {

		// 해당 폴더에 이미 현재 레시피가 담겨있는지 검사
		int isScrapped = recipesDao.getIsScrapped(paraMap);
		
		if(isScrapped == 1) {
			recipesDao.deleteFromFolder(paraMap);
			return "removed";
		}
		else {
			recipesDao.insertIntoFolder(paraMap);
			return "added";
		}
	}


	// 스크래 폴더 생성하기
	@Override
	public String createFolder(Map<String, String> paraMap) {
		int n = recipesDao.createFolder(paraMap);
		if(n == 1) {
			return "success";
		}
		else {
			return "error";
		}
		
	}

	
	
	// ========================================================================================================================
	
	
	// 댓글/답글 작성, 수정, 삭제
	
	@Transactional
	@Override
	public boolean addRecipeComment(RecipeCommentDTO dto) {
		return recipesDao.insertRecipeComment(dto) == 1;
	}

	@Transactional
	@Override
	public boolean modifyRecipeComment(RecipeCommentDTO dto) {
		return recipesDao.updateRecipeComment(dto) == 1;
	}

	@Transactional
	@Override
	public boolean removeRecipeComment(Long commentseq, long userseq) {
		Map<String, Object> paraMap = new HashMap<>();
	    paraMap.put("commentseq", commentseq);
	    paraMap.put("fk_userseq", userseq);
	    return recipesDao.deleteRecipeComment(paraMap) >= 1;
	}


	// ========================================================================================================================
	
	// 리뷰 등록하기
	@Override
	public boolean addReview(RecipeReviewDTO dto) {
		int n = recipesDao.addReview(dto);
		return n == 1 ? true : false;
	}


	// 리뷰 답글 작성하기
	@Override
	public boolean addReviewReply(Map<String, String> paraMap) {
		int n = recipesDao.addReviewReply(paraMap);
		return n == 1 ? true : false;
	}


	// 기존 리뷰 조회하기
	@Override
	public RecipeReviewDTO getReviewBySeq(Long reviewseq) {
		return recipesDao.getReviewBySeq(reviewseq);
	}


	// 리뷰 수정하기
	@Override
	public boolean editReview(RecipeReviewDTO dto) {
		int n = recipesDao.editReview(dto);
		return n == 1 ? true : false;
	}


	// 리뷰 삭제하기
	@Override
	public boolean deleteReview(String reviewseq) {
		int n = recipesDao.deleteReview(reviewseq);
		return n == 1 ? true : false;
	}





	

}
