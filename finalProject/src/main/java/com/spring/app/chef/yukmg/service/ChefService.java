package com.spring.app.chef.yukmg.service;

import java.util.List;
import java.util.Map;

import com.spring.app.chef.yukmg.domain.ChefDTO;

public interface ChefService {

	// 총 셰프 수 조회 (페이징 계산용)
    int getTotalChefCount(Map<String, String> paraMap);
	
    // 셰프 랭킹 페이징 목록 조회
	List<ChefDTO> getChefRanking(Map<String, String> paraMap);

}
