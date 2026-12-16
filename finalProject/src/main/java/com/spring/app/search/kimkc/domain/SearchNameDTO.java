package com.spring.app.search.kimkc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchNameDTO {
	
	private Long searchseq;       // 검색어 번호                
	private String searchname;    // 검색어 
}
