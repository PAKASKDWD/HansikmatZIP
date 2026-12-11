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
public class RecipeCommentDTO {

	private Long depth;							// 레벨 나타내는 용도
	
	private Long commentseq;           			// 댓글번호                
	private Long fk_recipeseq;         			// 레시피번호
	private Long fk_userseq;           			// 회원번호
	private Long parent_commentseq;    			// 상위댓글번호
	private String comment_content;      		// 내용
	private LocalDateTime comment_created_at;   // 작성일시
	
	// join 해올거
    private String nickname; 			// 닉네임(join)
    private String profile_sysfilename;	// 프로필 시스템파일명(join)
}
