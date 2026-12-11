package com.spring.app.chef.yukmg.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.chef.yukmg.domain.ChefDTO;
import com.spring.app.chef.yukmg.model.ChefDAO;
import com.spring.app.common.AES256;
import com.spring.app.notice.yukmg.service.NoticeService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class ChefService_imple implements ChefService {

	private final ChefDAO chefDAO;	
	private final AES256 aes256;	
	private final NoticeService noticeService;	// 알람 확인용

	// 총 셰프 수 조회 (페이징 계산용)
	@Override
	public int getTotalChefCount(Map<String, String> paraMap) {
		int totalCount = chefDAO.getTotalChefCount(paraMap);
		return totalCount;
	}

	// 셰프 랭킹 페이징 목록 조회
	@Override
	public List<ChefDTO> getChefRanking(Map<String, String> paraMap) {
		List<ChefDTO> userDTOList = chefDAO.getChefRanking(paraMap);
		return userDTOList;
	}
	
	// 1. userid로 userseq 조회
	@Override
	public Long getUserseqByUserid(String userid) {
	    return chefDAO.getUserseqByUserid(userid);
	}

	// 2. 팔로우 토글 (있으면 삭제, 없으면 등록)
	@Override
	@Transactional
	public boolean toggleFollow(Long followerUserseq, Long followingUserseq) {
	    Map<String, Long> paraMap = new HashMap<>();
	    paraMap.put("followerUserseq", followerUserseq);
	    paraMap.put("followingUserseq", followingUserseq);

	    int count = chefDAO.checkFollow(paraMap);
	    if (count > 0) {
	    	chefDAO.deleteFollow(paraMap);
	        return false; // 언팔로우됨
	    } else {
	    	chefDAO.insertFollow(paraMap);
	    	
	    	// ◀ 3. 팔로우 등록 직후 알림 생성 호출 (Long -> int 변환)
	    	noticeService.createFollowNotice(followingUserseq.intValue(), followerUserseq.intValue());
	    	
	        return true;  // 팔로우됨
	    }
	}

	// 3. 특정 쉐프의 최신 팔로워 수 조회
	@Override
	public int getFollowerCount(Long followingUserseq) {
	    return chefDAO.getFollowerCount(followingUserseq);
	}
	
	// 팔로잉 쉐프 카운트
	@Override
	public int getTotalFollowingChefCount(Map<String, String> paraMap) {
	    return chefDAO.getTotalFollowingChefCount(paraMap);
	}
	
	// 팔로잉 쉐프 리스트
	@Override
	public List<ChefDTO> getFollowingChefList(Map<String, String> paraMap) {
	    return chefDAO.getFollowingChefList(paraMap);
	}

}
