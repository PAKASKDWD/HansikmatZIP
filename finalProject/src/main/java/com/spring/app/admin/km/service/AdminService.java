package com.spring.app.admin.km.service;

import java.util.List;
import java.util.Map;

public interface AdminService {

	// 오늘자 멤버쉽수
	int todaymembership();

	// 오늘자 신규 레시피 수
	int todaywriterecipe();

	// 오늘자 신규 쉐프 수
	int todaynewchef();

	// 오늘자 문의사항 
	List<Map<String, Object>> todayqna();

	// 마감임박 이벤트
	List<Map<String, Object>> endevent();

	// 검수 할 레시피 보여주기
	List<Map<String, Object>> revealrecipe(String currentShowPageNo);

	// 총 검수 할 레시피 건수 (totalCount)
	int getTotalRecipeCount();

	// 승인시
	int recipeReveal(Map<String, String> map);

	// 반려시
	int recipeRejectReveal(Map<String, String> map);

	// 차트그리기
	List<Map<String, Object>> recipeCategoryChart();

	// 총 검수할 쉐프 건수
	int getTotalChefCount();

	// 검수할 쉐프 보여주기
	List<Map<String, Object>> revealchef(String currentShowPageNo);

	// 승인시
	int chefReveal(String fk_userseq);

	// 쉐프 반려시
	int chefRejectReveal(Map<String, String> map);

	// 쉐프가 될 사람 레시피 가져오기
	List<Map<String, String>> chefRecipe(Long userseq);

	
	


}
