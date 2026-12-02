package com.spring.app.chef.yukmg.model;

import java.util.List;
import java.util.Map;

import com.spring.app.chef.yukmg.domain.ChefDTO;

public interface ChefDAO {

	// 총 셰프 수 조회 (페이징 계산용)
	int getTotalChefCount(Map<String, String> paraMap);
	
	// 셰프 랭킹 페이징 목록 조회
	List<ChefDTO> getChefRanking(Map<String, String> paraMap);
	
	Long getUserseqByUserid(String userid);
	int checkFollow(Map<String, Long> paraMap);
	int insertFollow(Map<String, Long> paraMap);
	int deleteFollow(Map<String, Long> paraMap);
	int getFollowerCount(Long followingUserseq);
	
	// 팔로잉 쉐프 카운트
	int getTotalFollowingChefCount(Map<String, String> paraMap);
	
	// 팔로잉 쉐프 리스트
	List<ChefDTO> getFollowingChefList(Map<String, String> paraMap);
}
