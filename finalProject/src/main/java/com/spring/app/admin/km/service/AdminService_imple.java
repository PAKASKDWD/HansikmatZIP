package com.spring.app.admin.km.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.admin.km.model.AdminDAO;

import lombok.RequiredArgsConstructor;

//==== Service 선언 ==== //
//트랜잭션 처리를 담당하는 곳, 업무를 처리하는 곳, 비지니스(Business)단

@Service
@RequiredArgsConstructor
public class AdminService_imple implements AdminService {

	private final AdminDAO adminDao;

	// 오늘자 멤버쉽수
	@Override
	public int todaymembership() {
		
		return adminDao.todaymembership();
	}

	// 오늘자 신규 레시피 수
	@Override
	public int todaywriterecipe() {
		
		return adminDao.todaywriterecipe();
	}

	// 오늘자 신규 쉐프 수
	@Override
	public int todaynewchef() {
		
		return adminDao.todaynewchef();
	}

	// 문의사항 불러오기 5개만
	@Override
	public List<Map<String, Object>> todayqna() {
		
		return adminDao.todayqna();
	}
	
	// 마감임박 이벤트
	@Override
	public List<Map<String, Object>> endevent() {
		
		return adminDao.endevent();
	}

	// 검수 할 레시피 보여주기
	@Override
	public List<Map<String, Object>> revealrecipe(String currentShowPageNo) {
		
		return adminDao.revealrecipe(currentShowPageNo);
	}

	// 총 검수 할 레시피 건수 (totalCount)
	@Override
	public int getTotalRecipeCount() {
		
		return adminDao.getTotalRecipeCount();
	}

	// 승인시
	@Override
	@Transactional
	public int recipeReveal(Map<String, String> map) {

		// 1. 레시피 테이블 update 해주기
		int n1 = adminDao.recipeReveal(map);
		
		// 2. 검수 테이블에 추가해주기
		int n2 = adminDao.insertReveal(map);
		
		// 3. 알림 테이블에 추가해주기
		int n3 = adminDao.insertnotice(map);
		
		// 4. 실패시 롤백
		if (n1 == 0 || n2 == 0 || n3 == 0) {
			
			throw new RuntimeException("레시피 승인 중 오류 발생");
		}
		
		return 1;
	}
	
	// 반려시
	@Override
	@Transactional
	public int recipeRejectReveal(Map<String, String> map) {

		// 1. 레시피 테이블 update 해주기
		int n1 = adminDao.recipeRejectReveal(map);
		
		// 2. 검수 테이블에 추가해주기
		int n2 = adminDao.insertRejectReveal(map);
		
		// 3. 알림 테이블에 추가해주기
		int n3 = adminDao.insertRejectnotice(map);
		
		// 4. 실패시 롤백
		if (n1 == 0 || n2 == 0 || n3 == 0) {
			
			throw new RuntimeException("레시피 반려 중 오류 발생");
		}
		
		return 1;
	}

	// 차트 그리기
	@Override
	public List<Map<String, Object>> recipeCategoryChart() {
		
		
		
		return adminDao.recipeCategoryChart();
	}
	
	
	// 총 검수 할 레시피 건수 (totalCount)
	@Override
	public int getTotalChefCount() {
		
		return adminDao.getTotalChefCount();
	}

	// 검수할 쉐프 보여주기
	@Override
	public List<Map<String, Object>> revealchef(String currentShowPageNo) {
		
		return adminDao.revealchef(currentShowPageNo);
	}

	// 승인시
	@Override
	@Transactional
	public int chefReveal(String fk_userseq) {
		
		// 1. 권한 테이블 insert 해주기
		int n1 = adminDao.chefReveal(fk_userseq);
		
		// 2. 신청 목록 테이블에 update 해주기
		int n2 = adminDao.updateReveal(fk_userseq);
		
		// 3. 알림 테이블에 추가해주기
		int n3 = adminDao.chefNotice(fk_userseq);

		// 4. 실패시 롤백
		if (n1 == 0 || n2 == 0 || n3 == 0) {
			
			throw new RuntimeException("쉐프 승인중 오류 발생");
		}
		
		return 1;
	}

	// 쉐프 반려시
	@Override
	@Transactional
	public int chefRejectReveal(Map<String, String> map) {
		
		// 1. 신청 목록 테이블에 update 해주기
		int n1 = adminDao.updateRejectReveal(map);
		
		// 2. 알림 테이블에 추가해주기
		int n2 = adminDao.chefRejectNotice(map);

		// 3. 실패시 롤백
		if (n1 == 0 || n2 == 0) {
			
			throw new RuntimeException("쉐프 승인중 오류 발생");
		}
		
		return 1;
	}

	// 쉐프가 될 사람 레시피 가져오기
	@Override
	public List<Map<String, String>> chefRecipe(Long userseq) {
		
		return adminDao.chefRecipe(userseq);
	}
}
