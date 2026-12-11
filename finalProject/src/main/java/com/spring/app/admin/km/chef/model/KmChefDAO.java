package com.spring.app.admin.km.chef.model;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface KmChefDAO {

	// 유저 레시피수 가져오기
	int recipeCount(long userseq);

	// 유저 쉐프 신청하기
	int chefApply(long userseq);

	// 유저 중복 클릭 방지하기
	String applyReveal(long userseq);

	
}
