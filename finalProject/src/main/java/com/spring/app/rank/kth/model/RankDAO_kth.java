package com.spring.app.rank.kth.model;

import java.util.List;
import java.util.Map;

public interface RankDAO_kth {
    
	List<Map<String, Object>> getRecipeRank(String period);
    
    
    List<Map<String, Object>> getKeywordRank(String period);
    
    // 레시피 조회수 집계
    void increaseRecipeRank(long recipeseq);
    
    // 검색어 검색 횟수 집계
    void increaseSearchRank(String keyword);
    
}
