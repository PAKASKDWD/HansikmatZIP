package com.spring.app.mypage.kth.model;

import java.util.List;
import java.util.Map;

import com.spring.app.member.kth.domain.MemberDTO_kth;

public interface MypageDAO_kth {

    // 회원의 기존 프로필 사진 정보 조회
    MemberDTO_kth getProfile(long userseq);

    // 프로필 사진 등록 및 변경
    int updateProfile(Map<String, Object> paraMap);

    // 기본 프로필로 변경
    int deleteProfile(long userseq);

    // 화면 출력용 프로필 사진 조회
    String getProfileFilename(long userseq);

    //소개글 조회
    String getSummary(long userseq);
    
    //소개글 수정
    int updateSummary(Map<String, Object> paraMap);
    
    //레시피 수 조회
	int getRecipeCount(long userseq);
	
	//팔로워 수
	int getFollowerCount(long userseq);
	
	//팔로잉 수
	int getFollowingCount(long userseq);
	
	// 내 레시피 전체 개수
	int getMyRecipeTotalCount(Map<String, Object> paraMap);

	// 내 레시피 목록 조회
	List<Map<String, Object>> getMyRecipes(Map<String, Object> paraMap);

	// 게시 상태별 레시피 개수
	Map<String, Object> getMyRecipeCounts(long userseq);
	
	// 내가 작성한 댓글 전체 개수 조회
	int getMyCommentTotalCount(Map<String, Object> paraMap);

	// 내가 작성한 댓글 목록 조회 (페이징)
	List<Map<String, Object>> getMyComments(Map<String, Object> paraMap);

	// 내가 작성한 요리후기 전체 개수 조회
	int getMyReviewTotalCount(Map<String, Object> paraMap);

	// 내가 작성한 요리후기 목록 조회 (페이징)
	List<Map<String, Object>> getMyReviews(Map<String, Object> paraMap);
	
	// 작성한 댓글 및 받은 댓글 건수
	Map<String, Object> getMyCommentCounts(long userseq);

	// 작성한 후기 및 받은 후기 건수
	Map<String, Object> getMyReviewCounts(long userseq);
	
	
	// 기본 스크랩 폴더 생성
	int createDefaultScrapFolder(long userseq);

	// 스크랩 폴더 목록 조회
	List<Map<String, Object>> getScrapFolders(long userseq);

	// 스크랩 폴더 추가
	int createScrapFolder(Map<String, Object> paraMap);

	// 스크랩 폴더 삭제
	int deleteScrapFolder(Map<String, Object> paraMap);

	// 선택한 폴더 정보 조회
	Map<String, Object> getScrapFolder(Map<String, Object> paraMap);

	// 폴더 내 레시피 전체 개수
	int getScrapRecipeTotalCount(Map<String, Object> paraMap);

	// 폴더 내 레시피 목록 조회
	List<Map<String, Object>> getScrapRecipes(Map<String, Object> paraMap);

	// 레시피 스크랩 추가
	int addScrapRecipe(Map<String, Object> paraMap);

	// 레시피 스크랩 삭제
	int deleteScrapRecipe(Map<String, Object> paraMap);


}