package com.spring.app.chef.yukmg.model;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import com.spring.app.chef.yukmg.domain.ChefDTO;
import com.spring.app.common.AES256;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ChefDAO_imple implements ChefDAO {

	@Qualifier("sqlsession")
	private final SqlSessionTemplate sqlsession;
	
	private final AES256 aes256;
	
	// 총 셰프 수 조회 (페이징 계산용)
	@Override
	public int getTotalChefCount(Map<String, String> paraMap) {
		int totalCount = sqlsession.selectOne("chef.getTotalChefCount", paraMap);
	    return totalCount;
	}

	// 셰프 랭킹 페이징 목록 조회
	@Override
	public List<ChefDTO> getChefRanking(Map<String, String> paraMap) {
	    return sqlsession.selectList("chef.getChefRanking", paraMap);
	}
	
	// 1. userid로 userseq 조회
	@Override
	public Long getUserseqByUserid(String userid) {
	    return sqlsession.selectOne("chef.getUserseqByUserid", userid);
	}

	// 2. 팔로우 여부 확인
	@Override
	public int checkFollow(Map<String, Long> paraMap) {
	    return sqlsession.selectOne("chef.checkFollow", paraMap);
	}

	// 3. 팔로우 등록
	@Override
	public int insertFollow(Map<String, Long> paraMap) {
	    return sqlsession.insert("chef.insertFollow", paraMap);
	}

	// 4. 팔로우 취소 (언팔로우)
	@Override
	public int deleteFollow(Map<String, Long> paraMap) {
	    return sqlsession.delete("chef.deleteFollow", paraMap);
	}

	// 5. 특정 쉐프의 최신 팔로워 수 조회
	@Override
	public int getFollowerCount(Long followingUserseq) {
	    return sqlsession.selectOne("chef.getFollowerCount", followingUserseq);
	}
	
	// 팔로잉 쉐프 카운트
	@Override
	public int getTotalFollowingChefCount(Map<String, String> paraMap) {
	    return sqlsession.selectOne("chef.getTotalFollowingChefCount", paraMap);
	}

	// 팔로잉 쉐프 리스트
	@Override
	public List<ChefDTO> getFollowingChefList(Map<String, String> paraMap) {
	    return sqlsession.selectList("chef.getFollowingChefList", paraMap);
	}
}
