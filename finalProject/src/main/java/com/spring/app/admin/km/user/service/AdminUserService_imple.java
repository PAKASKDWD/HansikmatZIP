package com.spring.app.admin.km.user.service;

import static com.spring.app.entity.km.QUser.user;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.admin.km.user.domain.UserDTO;
import com.spring.app.admin.km.user.repository.AdminUserRepository;
import com.spring.app.common.AES256;
import com.spring.app.entity.km.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminUserService_imple implements AdminUserService {

	private final AdminUserRepository adminUserRepository;
	private final JPAQueryFactory jPAQueryFactory;
	
	private final AES256 aes;
	
	@Override
	public int getTotalUserCount(Map<String, String> paraMap) {
		
		String searchWord = paraMap.get("searchWord");
		
		long n = jPAQueryFactory
				 .select(user.count()) // count 컬럼
				 .from(user)
				 .where(searchWord != null && !searchWord.isBlank()
		                ? user.nickname.contains(searchWord.trim())
		                : null,
		                user.passwd.length().goe(15))
				 .fetchOne();
		
		return (int)n;
	}


	@Override
	@Transactional(readOnly = true)
	public List<UserDTO> adminUser(Map<String, String> paraMap) {
		
		String searchWord = paraMap.get("searchWord");

	    int currentShowPageNo =
	            Integer.parseInt(paraMap.get("currentShowPageNo"));


	    List<User> userList = jPAQueryFactory
	            .selectFrom(user)
	            .where(searchWord != null && !searchWord.isBlank()
	                   ? user.nickname.contains(searchWord.trim())
	                   : null,
	                   user.passwd.length().goe(15))
	            .orderBy(user.userseq.desc())
	            .offset((currentShowPageNo - 1L) * 10)
	            .limit(10)
	            .fetch();

	    return userList.stream()
	                   .map(u -> {

	                       UserDTO dto = u.toDTO();

	                       try {
	                           if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
	                               dto.setEmail(aes.decrypt(dto.getEmail()));
	                           }

	                           if (dto.getMobile() != null && !dto.getMobile().isBlank()) {
	                               dto.setMobile(aes.decrypt(dto.getMobile()));
	                           }

	                       } catch (Exception e) {
	                           throw new IllegalStateException("회원정보 복호화 실패", e);
	                       }

	                       return dto;

	                   })
	                   .toList();
	}
}
