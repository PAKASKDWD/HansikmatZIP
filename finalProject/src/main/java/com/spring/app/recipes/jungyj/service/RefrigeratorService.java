package com.spring.app.recipes.jungyj.service;

import java.util.List;

public interface RefrigeratorService {

	// 회원의 저장된 냉장고 재료 조회
    List<String> getFridgeIngredients(long userseq);

    // 회원의 냉장고 재료 전체 동기화 저장 (저장된 최종 목록 반환)
    List<String> saveFridgeIngredients(long userseq, List<String> ingredients);
}
