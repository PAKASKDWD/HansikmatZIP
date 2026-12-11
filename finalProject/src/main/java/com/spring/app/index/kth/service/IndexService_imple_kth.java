package com.spring.app.index.kth.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.app.index.kth.model.IndexDAO_kth;

@Service
public class IndexService_imple_kth implements IndexService_kth {

    @Autowired
    private IndexDAO_kth dao;

    // 최신 레시피 조회
    @Override
    public List<Map<String, Object>> getLatestRecipes() {
        return dao.getLatestRecipes();
    }

    // 베스트 레시피 조회
    @Override
    public List<Map<String, Object>> getBestRecipes() {
        return dao.getBestRecipes();
    }

    // 오늘의 레시피 조회
    @Override
    public Map<String, Object> getTodayRecipe() {
        return dao.getTodayRecipe();
    }

    // 최근 본 레시피 조회
    @Override
    public List<Map<String, Object>> getRecentRecipes(List<String> list) {
        return dao.getRecentRecipes(list);
    }

    // 이달의 셰프 조회
    @Override
    public List<Map<String, Object>> getMonthlyChefs() {
        return dao.getMonthlyChefs();
    }
    
    // 메인 페이지 이벤트 배너 조회
    @Override
    public List<Map<String, Object>> getActiveEvents() {
        return dao.getActiveEvents();
    }

    
}
