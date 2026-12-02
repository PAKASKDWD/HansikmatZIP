package com.spring.app.chef.yukmg.service;

import java.util.List;
import java.util.Map;

import com.spring.app.chef.yukmg.domain.ChefDTO;

public interface ChefService {

	// 총 셰프 수 조회 (페이징 계산용)
    int getTotalChefCount(Map<String, String> paraMap);
	
    // 셰프 랭킹 페이징 목록 조회
	List<ChefDTO> getChefRanking(Map<String, String> paraMap);
	
	// 1. userid로 userseq 조회
	Long getUserseqByUserid(String userid);
		
	// 2. 팔로우 토글 (있으면 삭제, 없으면 등록)
	boolean toggleFollow(Long followerUserseq, Long followingUserseq);
	
	// 3. 특정 쉐프의 최신 팔로워 수 조회
	int getFollowerCount(Long followingUserseq);
	
	// 팔로잉 쉐프 카운트
	int getTotalFollowingChefCount(Map<String, String> paraMap);
	
	// 팔로잉 쉐프 리스트
	List<ChefDTO> getFollowingChefList(Map<String, String> paraMap);
}
