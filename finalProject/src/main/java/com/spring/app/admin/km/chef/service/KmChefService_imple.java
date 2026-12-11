package com.spring.app.admin.km.chef.service;

import org.springframework.stereotype.Service;

import com.spring.app.admin.km.chef.model.KmChefDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KmChefService_imple implements KmChefService {
	
	private final KmChefDAO dao;

	// 유저 레시피수 가져오기
	@Override
	public int recipeCount(long userseq) {
		
		return dao.recipeCount(userseq);
	}

	// 유저 쉐프 신청하기
	@Override
	public int chefApply(long userseq) {
		
		return dao.chefApply(userseq);
	}

	// 유저 중복 클릭 방지하기
	@Override
	public String applyReveal(long userseq) {
		
		return dao.applyReveal(userseq);
	}
}
