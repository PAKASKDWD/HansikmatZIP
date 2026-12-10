package com.spring.app.admin.km.user.service;

import java.util.List;
import java.util.Map;

import com.spring.app.admin.km.user.domain.UserDTO;

public interface AdminUserService {

	// 총 유저 수 구하기
	int getTotalUserCount(Map<String, String> paraMap);

	// 회원리스트 구하기
	List<UserDTO> adminUser(Map<String, String> paraMap);

}
