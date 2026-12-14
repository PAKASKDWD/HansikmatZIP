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
	int getTotalRecipeCount();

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

	// 총 검수할 쉐프 건수
	int getTotalChefCount();

	// 검수할 쉐프 보여주기
	List<Map<String, Object>> revealchef(String currentShowPageNo);

	// 권한 테이블에 insert 해주기
	int chefReveal(String fk_userseq);

	// 쉐프 신청목록 테이블에 update 해주기
	int updateReveal(String fk_userseq);

	// 알림 테이블에 insert 해주기
	int chefNotice(String fk_userseq);

	// 쉐프 신청 목록 업데이트 해주기
	int updateRejectReveal(Map<String, String> map);

	// 쉐프 반려 알림 테이블 넣어주기
	int chefRejectNotice(Map<String, String> map);

	// 쉐프 신청 상세페이지 보기
	List<Map<String, String>> chefRecipe(Long userseq);
	
	
}
