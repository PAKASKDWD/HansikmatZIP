package com.spring.app.index.kth.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class IndexDAO_imple_kth implements IndexDAO_kth {

    @Autowired
    private SqlSessionTemplate sqlsession;

    // 최신 레시피 8개 조회
    @Override
    public List<Map<String, Object>> getLatestRecipes() {
        return sqlsession.selectList("index_kth.getLatestRecipes");
    }

    // 베스트 레시피 8개 조회
    @Override
    public List<Map<String, Object>> getBestRecipes() {
        return sqlsession.selectList("index_kth.getBestRecipes");
    }

    // 오늘의 레시피 1개 조회
    @Override
    public Map<String, Object> getTodayRecipe() {
        return sqlsession.selectOne("index_kth.getTodayRecipe");
    }

    // 최근 본 레시피 조회
    @Override
    public List<Map<String, Object>> getRecentRecipes(List<String> list) {

        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        return sqlsession.selectList("index_kth.getRecentRecipes", list);
    }

    // 이달의 셰프 4명 조회
    @Override
    public List<Map<String, Object>> getMonthlyChefs() {
        return sqlsession.selectList("index_kth.getMonthlyChefs");
    }
    
    // 메인 페이지 이벤트 배너 조회
    @Override
    public List<Map<String, Object>> getActiveEvents() {
        return sqlsession.selectList("index_kth.getActiveEvents");
    }

}