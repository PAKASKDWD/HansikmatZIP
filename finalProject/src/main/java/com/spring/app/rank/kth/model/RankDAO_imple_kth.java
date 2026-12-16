package com.spring.app.rank.kth.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class RankDAO_imple_kth implements RankDAO_kth {

    private final SqlSession sqlsession;

    @Override
    public List<Map<String, Object>> getRecipeRank(String period) {
        return sqlsession.selectList("rank_kth.getRecipeRank", Map.of("period", period));
    }

    @Override
    public List<Map<String, Object>> getKeywordRank(String period) {
        return sqlsession.selectList("rank_kth.getKeywordRank", Map.of("period", period));
    }
    
    
    // 레시피 랭킹 조회수 저장
    @Override
    public void increaseRecipeRank(long recipeseq) {
        sqlsession.insert("rank_kth.insertRecipeRank",
                Map.of("recipeseq", recipeseq));
    }

    // 검색어 랭킹 조회수 저장
    @Override
    public void increaseSearchRank(String keyword) {
        sqlsession.insert("rank_kth.insertSearchRank",
                Map.of("keyword", keyword));
    }
}
