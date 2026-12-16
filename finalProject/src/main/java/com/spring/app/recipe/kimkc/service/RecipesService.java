package com.spring.app.recipe.kimkc.service;

import java.util.List;
import java.util.Map;

import com.spring.app.recipe.kimkc.domain.AiReviewSummaryDTO;
import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;
import com.spring.app.recipe.kimkc.domain.ScrapFolderDTO;

public interface RecipesService {

	// 레시피 정보 가져오기
	RecipeDTO getRecipeDetail(String recipeseq);
	
	// 팔로우 하기
	void followUser(long followerUserseq, int followingUserseq, String followerNick);

	// 언팔로우 하기
	void unfollowUser(long followerUserseq, int followingUserseq);
	
	
	// 멤버십 활성화 여부 갖고오기
	boolean isMembershipActive(long userseq);
	
	// 조회수 증가 시키기
	void increaseViewCount(String recipeseq);

	// 레시피 완성 사진 갖고오기
	List<FinishedImageDTO> getFinishedImgList(String recipeseq);

	// 레시피 요리 순서 갖고오기
	List<CookOrderDTO> getCookOrderList(String recipeseq);

	// 재료 묶음 및 재료 갖고오기
	List<IngredientBundleDTO> getIngredientBundleList(String recipeseq);

	// 레시피 태그 갖고오기
	List<RecipeTagDTO> getTagList(String recipeseq);

	// 레시피 댓글 목록 갖고오기
	List<RecipeCommentDTO> getCommentList(Map<String, Object> paraMap);
	
	// 댓글 총 갯수 구하기
	int getAllCommentCount(String recipeseq);
	
	// 최상위 댓글 개수만 갖고오기
	int getRootCommentTotalCount(String recipeseq);

	// 레시피 리뷰 목록 갖고오기
	List<RecipeReviewDTO> getReviewList(Map<String, Object> reviewParaMap);
	
	// 리뷰 총 갯수 구하기
	int getReviewTotalCount(String recipeseq);

	// 레시피 스크랩 수 갖고오기
	Long getScrapCount(String recipeseq);

	// 레시피 노트 가져오기
	String getNoteContent(Map<String, String> paraMap);

	// 레시피 노트 수정/작성 하기
	int writeNote(Map<String, String> paraMap);

	// 작성자 팔로잉 여부 구하기
	boolean getIsFollowing(Map<String, Long> paraMap);
	
	
	
	
	// 내 스크랩 폴더 목록 조회
	List<ScrapFolderDTO> getScrapFolderList(Map<String, String> paraMap);

	// 스크랩 폴더에 레시피 담기 / 빼기
	String toggleRecipeScrap(Map<String, String> paraMap);

	// 스크랩 폴더 생성하기
	String createFolder(Map<String, String> paraMap);
	
	// 스크랩 폴더 삭제하기
	String deleteFolder(String folderseq);

	// 스크랩 폴더 수정하기 
	String editFolder(String folderseq, String foldername);
	
	
	
	// 댓글/답글 작성, 수정, 삭제
	boolean addRecipeComment(RecipeCommentDTO dto, String writerNick);

	boolean modifyRecipeComment(RecipeCommentDTO dto);

	boolean removeRecipeComment(Long commentseq, long userseq);

	
	
	
	// 이미 작성한 리뷰가 있는지 검사
	boolean hasWrittenReview(String recipeseq, long userseq);
	
	// 리뷰 등록하기
	boolean addReview(RecipeReviewDTO dto, String nickname);

	// 리뷰 답글 작성하기
	boolean addReviewReply(Map<String, String> paraMap);

	// 수정 시 기존 리뷰 조회용
	RecipeReviewDTO getReviewBySeq(Long reviewseq);

	// 리뷰 수정하기
	boolean editReview(RecipeReviewDTO dto);

	// 리뷰 삭제하기
	boolean deleteReview(String reviewseq);


	
	

	// 리뷰 요약 갖고오기
	AiReviewSummaryDTO getReviewSummary(String recipeseq);

	

	




	
	



	




	



	

}
