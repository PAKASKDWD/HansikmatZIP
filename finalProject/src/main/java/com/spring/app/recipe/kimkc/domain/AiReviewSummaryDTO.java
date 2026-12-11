package com.spring.app.recipe.kimkc.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiReviewSummaryDTO {

	private Long fk_recipeseq;      			// 레시피 번호 (PK & FK)
	private String ai_review;       			// AI 리뷰 요약 내용
	private Double ai_positive_rate;  			// 긍정 리뷰 비율 (예: 87.50)
	private Long ai_review_count;   			// 마지막 요약 시점의 리뷰 개수
	private LocalDateTime ai_updated_at;    	// 마지막 요약 생성/갱신 일시
	
}
