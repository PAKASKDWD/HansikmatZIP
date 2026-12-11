package com.spring.app.mypage.kth.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

public interface MypageService_kth {

	//프로필 업로드하기
	String uploadProfile(long userseq, MultipartFile profileImage);
    
	//프로필 사진 지우기
	void deleteProfile(long userseq);
	
	// 화면 출력용 프로필 사진 조회
	String getProfileFilename(long userseq);
	
	//소개글 조회
	String getSummary(long userseq);
	    
	//소개글 수정
	String updateSummary(long userseq, String summary);
	    
	//레시피 수 조회
	int getRecipeCount(long userseq);
	    
	//팔로워 수 조회
	int getFollowerCount(long userseq);
	   
	//팔로잉 수 조회
	int getFollowingCount(long userseq);
	
	// 내 레시피 전체 개수
	int getMyRecipeTotalCount(Map<String, Object> paraMap);

	// 내 레시피 목록 조회
	List<Map<String, Object>> getMyRecipes(Map<String, Object> paraMap);

	// 게시 상태별 레시피 개수
	Map<String, Object> getMyRecipeCounts(long userseq);
	
	// 내가 작성한 댓글 전체 개수 조회
	int getMyCommentTotalCount(Map<String, Object> paraMap);

	// 내가 작성한 댓글 목록 조회
	List<Map<String, Object>> getMyComments(Map<String, Object> paraMap);

	// 내가 작성한 요리후기 전체 개수 조회
	int getMyReviewTotalCount(Map<String, Object> paraMap);

	// 내가 작성한 요리후기 목록 조회
	List<Map<String, Object>> getMyReviews(Map<String, Object> paraMap);
	
	// 작성한 댓글 및 받은 댓글 건수
	Map<String, Object> getMyCommentCounts(long userseq);

	// 작성한 후기 및 받은 후기 건수
	Map<String, Object> getMyReviewCounts(long userseq);

	
}
