package com.spring.app.mypage.kth.service;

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

	
}
