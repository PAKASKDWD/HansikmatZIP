package com.spring.app.security.yukmg.model;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import com.spring.app.common.AES256;
import com.spring.app.security.yukmg.domain.UserDTO;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserDAO_imple implements UserDAO {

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
	public List<UserDTO> getChefRanking(Map<String, String> paraMap) {
	    return sqlsession.selectList("chef.getChefRanking", paraMap);
	}

}
