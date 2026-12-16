package com.spring.app.rank.kth.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.spring.app.rank.kth.model.RankDAO_kth;

@Service
public class RankService_imple_kth implements RankService_kth {
    private final RankDAO_kth dao;

    public RankService_imple_kth(RankDAO_kth dao) {
        this.dao = dao;
    }

    @Override
    public List<Map<String, Object>> getRecipeRank(String period) {
        return dao.getRecipeRank(period);
    }

    @Override
    public List<Map<String, Object>> getKeywordRank(String period) {
        return dao.getKeywordRank(period);
    }
    
    // 레시피 조회수 집계
    @Override
    public void increaseRecipeRank(long recipeseq) {
        dao.increaseRecipeRank(recipeseq);
    }

    // 검색어 검색 횟수 집계
    @Override
    public void increaseSearchRank(String keyword) {
        dao.increaseSearchRank(keyword);
    }
}
