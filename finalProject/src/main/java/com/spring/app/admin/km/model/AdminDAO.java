package com.spring.app.admin.km.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminDAO {

	// 오늘자 멤버쉽수
	int todaymembership();

	// 오늘자 신규 레시피 수
	int todaywriterecipe();

	// 오늘자 신규 쉐프 수
	int todaynewchef();

	// 오늘자 문의사항 수
	List<Map<String, Object>> todayqna();

	// 마감임박 이벤트
	List<Map<String, Object>> endevent();

	// 검수 할 레시피 보여주기
	List<Map<String, Object>> revealrecipe(String currentShowPageNo);

	// 총 검수 할 레시피 건수 (totalCount)
	int getTotalCount();

	// 승인시
	int recipeReveal(Map<String,String> map);

	// reveal 테이블에 추가
	int insertReveal(Map<String, String> map);

	// 알림 테이블에 추가
	int insertnotice(Map<String, String> map);

	// 반려시
	int recipeRejectReveal(Map<String, String> map);

	// 반려시 reveal 테이블에 추가
	int insertRejectReveal(Map<String, String> map);

	// 반려시 알림 테이블에 추가
	int insertRejectnotice(Map<String, String> map);

	// 차트 그리기
	List<Map<String, Object>> recipeCategoryChart();
	
}
