package com.spring.app.search.kimkc.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.search.kimkc.domain.SearchNameDTO;
import com.spring.app.search.kimkc.model.SearchRankDAO;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SearchRankService_imple implements SearchRankService{

	private final SearchRankDAO searchRankDAO;
    private List<SearchNameDTO> cachedKeywords = new ArrayList<>();
    
    // 동의어 매핑, 카테고리별 매핑 처리용 
    private static final Map<String, String> KEYWORD_ALIAS_MAP = Map.ofEntries(
	    // 1글자 핵심 재료
	    Map.entry("닭", "닭볶음탕"),
	    Map.entry("무", "소고기무국"),
	    Map.entry("김", "김국"),
	    Map.entry("전", "김치전"),
	    Map.entry("국", "미역국"),

	    // 2글자 이상 포괄 재료 / 카테고리 / 유의어
	    Map.entry("닭요리", "닭볶음탕"),
	    Map.entry("감자", "감자조림"),
	    Map.entry("감자요리", "감자조림"),
	    Map.entry("계란", "계란말이"),
	    Map.entry("달걀", "계란말이"),
	    Map.entry("달걀말이", "계란말이"),
	    Map.entry("달걀찜", "계란찜"),
	    Map.entry("달걀국", "계란국"),
	    Map.entry("김치", "김치찌개"),
	    Map.entry("김치요리", "김치찌개"),
	    Map.entry("오징어", "오징어볶음"),
	    Map.entry("미역", "미역국"),
	    Map.entry("콩나물", "콩나물무침"),
	    Map.entry("돼지고기", "제육볶음"),
	    Map.entry("돼지", "제육볶음"),
	    Map.entry("소고기", "소불고기"),
	    Map.entry("불고기", "소불고기"),
	    Map.entry("국수", "잔치국수"),
	    Map.entry("면", "잔치국수"),
	    Map.entry("갈비", "갈비찜"),
	    Map.entry("고등어", "고등어무조림"),
	    Map.entry("두부요리", "두부"),
	    Map.entry("두부조림", "두부"),
	    Map.entry("두부부침", "두부")
	);
    
    // =====================================================================================================================

    // 접속 시 미리 준비된 검색어 목록을 불러와야 한다
    @PostConstruct
    public void initKeywords() {
        List<SearchNameDTO> list = searchRankDAO.selectAllSearchNames();
        list.sort(Comparator
            .comparingInt((SearchNameDTO dto) -> normalize(dto.getSearchname()).length()).reversed()
            .thenComparingLong(SearchNameDTO::getSearchseq)
        );
        this.cachedKeywords = list;
        System.out.println("=== 로드된 기준 검색어 개수: " + this.cachedKeywords.size() + " ===");
    }

    
    
    // 컨트롤러에서 호출할 세션 중복 체크 메서드 (동기)
    @Override
    public boolean canCountSearch(String rawKeyword, HttpSession session) {
        String normalizedInput = normalize(rawKeyword);
        if (normalizedInput.isEmpty()) return false;

        String lastSearched = (String) session.getAttribute("LAST_SEARCH_KEYWORD");
        Long lastTime = (Long) session.getAttribute("LAST_SEARCH_TIME");
        long now = System.currentTimeMillis();

        if (normalizedInput.equals(lastSearched) && lastTime != null && (now - lastTime) < 60_000) {
        	System.out.println("[세션 중복 차단됨] 입력: " + rawKeyword + " / 정규화: " + normalizedInput);
            return false;
        }
        session.setAttribute("LAST_SEARCH_KEYWORD", normalizedInput);
        session.setAttribute("LAST_SEARCH_TIME", now);
        return true;
    }

    
    
    
    
    // 컨트롤러에서 직접 호출할 비동기 카운트 메서드
    @Override
    @Async
    @Transactional("transactionManager_myspringboot_user") 
    public void increaseViewAsync(String rawKeyword) {
    	String normalizedInput = normalize(rawKeyword);
    	
    	
    	// 0단계: 별칭 맵 일치 또는 포함 시 대표 검색어로 치환
        if (KEYWORD_ALIAS_MAP.containsKey(normalizedInput)) {
            normalizedInput = normalize(KEYWORD_ALIAS_MAP.get(normalizedInput));
        } else {
            for (Map.Entry<String, String> entry : KEYWORD_ALIAS_MAP.entrySet()) {
                // 1글자 키("닭", "무" 등)는 오탐 방지를 위해 정확 일치만 허용하고, 2글자 이상 별칭만 포함 허용
                if (entry.getKey().length() >= 2 && normalizedInput.contains(entry.getKey())) {
                    normalizedInput = normalize(entry.getValue());
                    break;
                }
            }
        }
    	
    	
    	
        String[] tokens = rawKeyword.trim().split("\\s+");

        SearchNameDTO matchedItem = null;

        // 1순위: 키워드 안에 기준 검색어가 포함된 경우
        for (SearchNameDTO item : cachedKeywords) {
            String target = normalize(item.getSearchname());
            if (target.isEmpty()) continue;

            boolean isMatched = (target.length() == 1)
                ? Arrays.asList(tokens).contains(target)
                : normalizedInput.contains(target);

            if (isMatched) {
                matchedItem = item;
                break;
            }
        }

        // 2순위: 1순위 매칭이 없고 키워드가 2글자 이상일 때, 기준 검색어가 키워드를 포함하는 경우 ("감자" -> "감자볶음")
        if (matchedItem == null && normalizedInput.length() >= 2) {
            for (SearchNameDTO item : cachedKeywords) {
                String target = normalize(item.getSearchname());
                if (target.contains(normalizedInput)) {
                    matchedItem = item;
                    break;
                }
            }
        }

        if (matchedItem != null) {
            System.out.println("[검색어 매칭 성공] 입력: " + rawKeyword + " -> 매칭: " + matchedItem.getSearchname());
            searchRankDAO.increaseSearchViewBySeq(matchedItem.getSearchseq());
        }
        

    }

    
    
    
    
    
    private String normalize(String text) {
        return text.replaceAll("[^가-힣a-zA-Z0-9]", "").toLowerCase();
    }
}
