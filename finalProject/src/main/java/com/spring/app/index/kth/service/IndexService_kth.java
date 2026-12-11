package com.spring.app.index.kth.service;

import java.util.List;
import java.util.Map;

public interface IndexService_kth {

    // 최신 레시피 조회
    List<Map<String, Object>> getLatestRecipes();

    // 베스트 레시피 조회
    List<Map<String, Object>> getBestRecipes();

    // 오늘의 레시피 조회
    Map<String, Object> getTodayRecipe();

    // 최근 본 레시피 조회
    List<Map<String, Object>> getRecentRecipes(List<String> list);

    // 이달의 셰프 조회
    List<Map<String, Object>> getMonthlyChefs();
    
    // 메인 페이지 이벤트 배너 조회
    List<Map<String, Object>> getActiveEvents();

}