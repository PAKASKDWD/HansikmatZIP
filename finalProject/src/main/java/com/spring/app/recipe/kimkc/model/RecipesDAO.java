package com.spring.app.recipe.kimkc.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.spring.app.recipe.kimkc.domain.AiReviewSummaryDTO;
import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;
import com.spring.app.recipe.kimkc.domain.ScrapFolderDTO;

@Mapper
public interface RecipesDAO {
	

	// 팔로우 하기
	int followUser(@Param("followerUserseq") long followerUserseq, @Param("followingUserseq") int followingUserseq);

	// 언팔로우 하기
	int unfollowUser(@Param("followerUserseq") long followerUserseq, @Param("followingUserseq") int followingUserseq);

	
	

	// 리뷰 평점 구하기
	Double getAvgRating(String recipeseq);
	
	
	
	// 멤버십 활성화 여부 갖고오기
	int isMembershipActive(long userseq);
	
	// 조회수 증가 시키기
	void increaseViewCount(String recipeseq);
	
	// 레시피 완성사진 갖고오기
	List<FinishedImageDTO> getFinishedImgList(String recipeseq);

	// 레시피 요리순서 갖고오기
	List<CookOrderDTO> getCookOrderList(String recipeseq);

	// 재료 묶음 및 재료 갖고오기
	List<IngredientBundleDTO> getIngredientBundleList(String recipeseq);

	// 레시피 태그 목록 갖고오기
	List<RecipeTagDTO> getTagList(String recipeseq);

	// 레시피 댓글 목록 갖고오기
	List<RecipeCommentDTO> getCommentList(Map<String, Object> paraMap);

	// 레시피 리뷰 목록 갖고오기
	List<RecipeReviewDTO> getReviewList(Map<String, Object> reviewParaMap);
	
	// 총 댓글 개수 구하기
	int getAllCommentCount(String recipeseq);
	
	// 최상위 댓글 개수만 구하기
	int getRootCommentTotalCount(String recipeseq);

	// 총 리뷰 개수 구하기
	int getReviewTotalCount(String recipeseq);

	// 레시피 스크랩 수 갖고오기
	Long getScrapCount(String recipeseq);

	// 레시피 노트 가져오기
	String getNoteContent(Map<String, String> paraMap);

	// 기존에 작성된 노트가 있는지 검사
	int isNoteWrited(Map<String, String> paraMap);
	
	// 레시피 노트 새로작성하기
	int writeNote(Map<String, String> paraMap);

	// 기존 레시피 노트 수정하기
	int updateNote(Map<String, String> paraMap);

	// 작성자 팔로잉 여부 구하기
	int getIsFollowing(Map<String, Long> paraMap);
	
	
	
	
	
	
	// 내 스크랩 폴더 목록 조회하기
	List<ScrapFolderDTO> getScrapFolderList(Map<String, String> paraMap);

	// 해당 폴더에 이미 현재 레시피가 담겨있는지 검사
	int getIsScrapped(Map<String, String> paraMap);

	// 폴더에서 레시피 삭제하기
	void deleteFromFolder(Map<String, String> paraMap);

	// 폴더에 레시피 추가하기
	void insertIntoFolder(Map<String, String> paraMap);

	// 스크랩 폴더 생성하기
	int createFolder(Map<String, String> paraMap);
	
	// 스크랩 폴더 삭제하기
	int deleteFolder(String folderseq);
	
	// 스크랩 폴더 수정하기
	int editFolder(@Param("folderseq") String folderseq, @Param("foldername") String foldername);

	
	
	// 댓글/답글 작성, 수정, 삭제
	int insertRecipeComment(RecipeCommentDTO dto);

	int updateRecipeComment(RecipeCommentDTO dto);

	int deleteRecipeComment(Map<String, Object> paraMap);

	
	

	// 이미 리뷰를 작성했는지 검사하기
	int hasWrittenReview(@Param("recipeseq") String recipeseq, @Param("userseq") long userseq);
	
	// 리뷰 등록하기
	int addReview(RecipeReviewDTO dto);

	// 리뷰 답글 작성하기
	int addReviewReply(Map<String, String> paraMap);

	// 기존 리뷰 조회하기
	RecipeReviewDTO getReviewBySeq(Long reviewseq);

	// 리뷰 수정하기
	int editReview(RecipeReviewDTO dto);

	// 리뷰 삭제하기
	int deleteReview(String reviewseq);


	// 리뷰 긍정 비율 구하기
	double getReviewPositiveRate(Long fk_recipeseq);



	// 최근 리뷰 30개 정보 갖고오기 (리뷰 요약용)
	List<RecipeReviewDTO> getRecentReviewsForAi(Long recipeSeq);

	// 리뷰 요약 저장하기
	void updateAiReviewSummary(Map<String, Object> paraMap);

	// 리뷰 요약 갖고오기
	AiReviewSummaryDTO getReviewSummary(String recipeseq);


	// AI 리뷰요약 삭제하기
	void deleteReviewSummary(long fk_recipeseq);

	
	
	
	// 레시피 작성자 번호 갖고오기
	Long getUserseqByRecipeseq(Long fk_recipeseq);

	// 부모 댓글의 작성자 번호 갖고오기
	Long getUserseqByCommentseq(Long parent_commentseq);

	// 삭제전 댓글 내용 조회하기
	Map<String, Object> getCommentInfoForNotice(@Param("commentseq") Long commentseq,
												@Param("userseq") long userseq);

	// 리뷰 정보 조회하기
	Map<String, Object> getReviewInfoForNotice(String reviewseq);

	// 닉네임 단순 조회
	String getUserNickname(Long userseq);


	



	










	



	

}
