package com.spring.app.search.kimkc.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.search.kimkc.domain.SearchNameDTO;

@Mapper
public interface SearchRankDAO {

	// 모든 검색어 갖고오기
	List<SearchNameDTO> selectAllSearchNames();

	// 검색어 조회수 증가시키기
	void increaseSearchViewBySeq(Long searchseq);

}
