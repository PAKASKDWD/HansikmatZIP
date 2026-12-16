package com.spring.app.search.kimkc.service;

import jakarta.servlet.http.HttpSession;

public interface SearchRankService {

	// 검색어 조회수 반영하기
	//void recordSearchKeyword(String keyword, HttpSession session);

	boolean canCountSearch(String rawKeyword, HttpSession session);

	void increaseViewAsync(String rawKeyword);

}
