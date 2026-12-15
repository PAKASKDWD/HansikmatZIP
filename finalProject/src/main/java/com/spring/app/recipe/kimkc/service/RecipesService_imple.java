package com.spring.app.recipe.kimkc.service;

import static com.spring.app.kimkc.entity.QRecipe.recipe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.ai.kimkc.service.AiReviewService;
import com.spring.app.kimkc.entity.Recipe;
import com.spring.app.notice.kimkc.model.NoticesDAO;
import com.spring.app.recipe.kimkc.domain.AiReviewSummaryDTO;
import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;
import com.spring.app.recipe.kimkc.domain.ScrapFolderDTO;
import com.spring.app.recipe.kimkc.model.RecipesDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecipesService_imple implements RecipesService{
	
	private final JPAQueryFactory jPAQueryFactory;
	private final RecipesDAO recipesDao;
	private final NoticesDAO noticesDao;
	
	private final AiReviewService aiReviewService;
	
	@Override
	@Transactional(readOnly = true)
	// 레시피 정보 갖고오기
	public RecipeDTO getRecipeDetail(String recipeseq) {
		// TODO Auto-generated method stub
		
		BooleanExpression condition = Expressions.TRUE;
		condition = condition.and(recipe.recipeSeq.eq(Long.parseLong(recipeseq)));
		
		Recipe rcp = jPAQueryFactory
				.selectFrom(recipe)
				.where(condition)
				.fetchOne();
		
		// 조회된게 없으면 null을 반환
		if (rcp == null) {
			return null;
		}
		
		// 리뷰 평점 구하기
		Double avg_rating = recipesDao.getAvgRating(recipeseq);
		
		return RecipeDTO.builder()
				.recipeseq(rcp.getRecipeSeq())
				.fk_userseq(rcp.getUser().getUserseq())
				.r_subject(rcp.getRSubject())
				.r_imgname(rcp.getRImgName())
				.r_intro(rcp.getRIntro())
				.r_url(rcp.getRUrl())
				.r_time(rcp.getRTime())
				.r_level(rcp.getRLevel())
				.people(rcp.getPeople())
				.paid_check(rcp.getPaidCheck())
				.tip_caution(rcp.getTipCaution())
				.r_views(rcp.getRViews())
				.ai_review(rcp.getAiReview())
				.ai_totalcalorie(rcp.getAiTotalCalorie())
				.r_writedate(rcp.getRWriteDate())
				.situation_ca(rcp.getSituationCa())
				.type_ca(rcp.getTypeCa())
				.main_ca(rcp.getMainCa())
				.recipe_ca(rcp.getRecipeCa())
				.view_check(rcp.getViewCheck())
				.nickname(rcp.getUser().getNickname())
				.profile_sysfilename(rcp.getUser().getProfileSysfilename())
				.summary(rcp.getUser().getSummary())
				.avg_rating(avg_rating)
				.build();
			
	}
	
	
	// ========================================================================================================================
	
	// 팔로우 하기
	@Transactional
	@Override
	public void followUser(long followerUserseq, int followingUserseq, String followerNick) {
		// 팔로우 알림을 같이 보내야 함
		int n = recipesDao.followUser(followerUserseq, followingUserseq);
		if (n > 0) {
			noticesDao.insertFollowNotice(followerUserseq, followingUserseq, followerNick);
		}
	}

	// 언팔로우 하기
	@Transactional
	@Override
	public void unfollowUser(long followerUserseq, int followingUserseq) {
		// 언팔로우 알림은 따로 없고, 만약 상대방이 아직 팔로우 알림을 열어보지 않은 경우에만 삭제하기.
		int n = recipesDao.unfollowUser(followerUserseq, followingUserseq);
		if(n > 0) {
			noticesDao.deleteFollowNotice(followerUserseq, followingUserseq);
		}
	}

	
	// ========================================================================================================================
	
	// 멤버십 활성화 여부 갖고오기
	@Override
	public boolean isMembershipActive(long userseq) {
		int n = recipesDao.isMembershipActive(userseq);
		return n == 1 ? true : false;
	}
	
	
	// ========================================================================================================================
	
	// 조회수 증가 시키기
	@Override
	public void increaseViewCount(String recipeseq) {
		recipesDao.increaseViewCount(recipeseq);
		
	}
	
	// ========================================================================================================================
	
	// 레시피 완성 사진 갖고오기
	@Override
	public List<FinishedImageDTO> getFinishedImgList(String recipeseq) {
		List<FinishedImageDTO> finishedImgList = recipesDao.getFinishedImgList(recipeseq);
		return finishedImgList;
	}

	
	// ========================================================================================================================

	// 레시피 요리순서 갖고오기
	@Override
	public List<CookOrderDTO> getCookOrderList(String recipeseq) {
		List<CookOrderDTO> cookOrderList = recipesDao.getCookOrderList(recipeseq);
		return cookOrderList;
	}

	// ========================================================================================================================
	
	// 재료 묶음 및 재료 갖고오기
	@Override
	public List<IngredientBundleDTO> getIngredientBundleList(String recipeseq) {
		List<IngredientBundleDTO> ingredientBundleList = recipesDao.getIngredientBundleList(recipeseq);
		return ingredientBundleList;
	}

	// ========================================================================================================================
	
	// 레시피 태그 갖고오기
	@Override
	public List<RecipeTagDTO> getTagList(String recipeseq) {
		List<RecipeTagDTO> tagList = recipesDao.getTagList(recipeseq);
		return tagList;
	}

	// ========================================================================================================================
	
	// 레시피 댓글 목록 갖고오기
	@Override
	public List<RecipeCommentDTO> getCommentList(Map<String, Object> paraMap) {
		List<RecipeCommentDTO> commentList = recipesDao.getCommentList(paraMap);
		return commentList;
	}

	// ========================================================================================================================

	// 레시피 리뷰 목록 갖고오기
	@Override
	public List<RecipeReviewDTO> getReviewList(Map<String, Object> reviewParaMap) {
		List<RecipeReviewDTO> reviewList = recipesDao.getReviewList(reviewParaMap);
		return reviewList;
	}

	// ========================================================================================================================
	
	// 댓글 총 개수 구하기
	@Override
	public int getAllCommentCount(String recipeseq) {
		return recipesDao.getAllCommentCount(recipeseq);
	}

	// 최상위 댓글만 개수 구하기
	@Override
	public int getRootCommentTotalCount(String recipeseq) {
		return recipesDao.getRootCommentTotalCount(recipeseq);
	}

	// 리뷰 총 개수 구하기
	@Override
	public int getReviewTotalCount(String recipeseq) {
		return recipesDao.getReviewTotalCount(recipeseq);
	}

	
	// ========================================================================================================================
	
	// 레시피 스크랩 수 갖고오기
	@Override
	public Long getScrapCount(String recipeseq) {
		Long scrapCount = recipesDao.getScrapCount(recipeseq);
		return scrapCount;
	}

	
	// 작성자 팔로잉 여부 구하기
	@Override
	public boolean getIsFollowing(Map<String, Long> paraMap) {
		int n = recipesDao.getIsFollowing(paraMap);
		return n == 1;
	}

	
	
	
	// ========================================================================================================================
	
	// 레시피 노트 갖고오기
	@Override
	public String getNoteContent(Map<String, String> paraMap) {
		String noteContent = recipesDao.getNoteContent(paraMap);
		return noteContent;
	}

	// ========================================================================================================================
	
	// 레시피 노트 수정/작성 하기
	@Override
	public int writeNote(Map<String, String> paraMap) {
		// 기존에 작성된 노트가 있는지 검사
		int n = recipesDao.isNoteWrited(paraMap);
		
		if(n > 0)
			return recipesDao.updateNote(paraMap);
		else
			return recipesDao.writeNote(paraMap);
			
	}

	
	
	
	
	
	
	
	
	
	// ========================================================================================================================
	
	// 내 스크랩 폴더 목록 조회
	@Override
	public List<ScrapFolderDTO> getScrapFolderList(Map<String, String> paraMap) {
		List<ScrapFolderDTO> folderList = recipesDao.getScrapFolderList(paraMap);
		return folderList;
	}


	// 스크랩 폴더에 레시피 담기 / 빼기
	@Override
	public String toggleRecipeScrap(Map<String, String> paraMap) {

		// 해당 폴더에 이미 현재 레시피가 담겨있는지 검사
		int isScrapped = recipesDao.getIsScrapped(paraMap);
		
		if(isScrapped == 1) {
			recipesDao.deleteFromFolder(paraMap);
			return "removed";
		}
		else {
			recipesDao.insertIntoFolder(paraMap);
			return "added";
		}
	}


	// 스크래 폴더 생성하기
	@Override
	public String createFolder(Map<String, String> paraMap) {
		int n = recipesDao.createFolder(paraMap);
		if(n == 1) {
			return "success";
		}
		else {
			return "error";
		}
		
	}
	
	
	// 스크랩 폴더 삭제하기
	@Override
	public String deleteFolder(String folderseq) {
		int n = recipesDao.deleteFolder(folderseq);
		return n == 1 ? "success" : "fail";
	}


	// 스크랩 폴더 수정하기
	@Override
	public String editFolder(String folderseq, String foldername) {
		int n = recipesDao.editFolder(folderseq, foldername);
		return n == 1? "success" : "fail";
	}

	
	
	// ========================================================================================================================
	
	
	// 댓글/답글 작성, 수정, 삭제
	
	@Transactional
	@Override
	public boolean addRecipeComment(RecipeCommentDTO dto, String writerNick) {
		int n = recipesDao.insertRecipeComment(dto);
		if(n <= 0) {
			return false;
		}
		
		long writerUserseq = dto.getFk_userseq(); // 현재 댓글/답글 작성자 번호
		
		
		Long targetUserseq = null;
	    String noticeContents = null;

	    if (dto.getParent_commentseq() == null) {
	        // 일반 댓글 -> 레시피 작성자 조회
	        targetUserseq = recipesDao.getUserseqByRecipeseq(dto.getFk_recipeseq());
	        noticeContents = "내 레시피에 새로운 댓글이 달렸습니다.\n\n"
	                       + writerNick + " : " + dto.getComment_content();
	    } else {
	        // 대댓글 -> 부모 댓글 작성자 조회
	        targetUserseq = recipesDao.getUserseqByCommentseq(dto.getParent_commentseq());
	        noticeContents = "내 댓글에 새로운 댓글이 달렸습니다.\n\n"
	                       + writerNick + " : " + dto.getComment_content();
	    }

	    // 2. 알림 대상이 존재하고, 본인(작성자)이 아닐 때만 알림 INSERT
	    if (targetUserseq != null && targetUserseq != writerUserseq) {
	        Map<String, String> paraMap = new HashMap<>();
	        paraMap.put("userseq", String.valueOf(targetUserseq));
	        paraMap.put("recipeseq", String.valueOf(dto.getFk_recipeseq()));
	        paraMap.put("noticeContents", noticeContents);

	        noticesDao.insertCommentToRcpNotice(paraMap);
	    }

	    return true;

		
	}

	@Transactional
	@Override
	public boolean modifyRecipeComment(RecipeCommentDTO dto) {
		return recipesDao.updateRecipeComment(dto) == 1;
	}

	@Transactional
	@Override
	public boolean removeRecipeComment(Long commentseq, long userseq) {
		Map<String, Object> paraMap = new HashMap<>();
		// 1. 댓글이 삭제되기 전에 알림 매칭용 정보(레시피 번호, 닉네임, 본문, 부모댓글여부) 먼저 조회
	    Map<String, Object> commentInfo = recipesDao.getCommentInfoForNotice(commentseq, userseq);

		
	    paraMap.put("commentseq", commentseq);
	    paraMap.put("fk_userseq", userseq);
	    
	    int n = recipesDao.deleteRecipeComment(paraMap);
	    if(n > 0) {
	    	if (commentInfo != null) {
	            long recipeseq = ((Number) commentInfo.get("fk_recipeseq")).longValue();
	            String writerNick = String.valueOf(commentInfo.get("nickname"));
	            String rawContent = String.valueOf(commentInfo.get("comment_content"));
	            boolean isReply = commentInfo.get("parent_commentseq") != null;



	            String prefix = isReply
	                    ? "내 댓글에 새로운 댓글이 달렸습니다.\n\n"
	                    : "내 레시피에 새로운 댓글이 달렸습니다.\n\n";
	            String noticeContents = prefix + writerNick + " : " + rawContent;

	            Map<String, Object> noticeMap = new HashMap<>();
	            noticeMap.put("recipeseq", recipeseq);
	            noticeMap.put("noticeContents", noticeContents);

	            // 3. 미열람(view_status = 0) 알림 삭제
	            noticesDao.deleteCommentToRcpNotice(noticeMap);
	        }
	        return true;
	    }
	    
    	return false;
	    		
	}


	// ========================================================================================================================

	// 이미 리뷰를 작성했는지 검사
	@Override
	public boolean hasWrittenReview(String recipeseq, long userseq) {
		int n = recipesDao.hasWrittenReview(recipeseq, userseq);
		return n >= 1;
	}
	
	
	// 리뷰 등록하기
	@Override
	@Transactional
	public boolean addReview(RecipeReviewDTO dto, String nickname) {
		
		int n = recipesDao.addReview(dto);
		if(n != 1) {
			return false;
		}
		
		//  레시피 작성자에게 새 리뷰 알림 전송 (본인 제외)
	    Long recipeWriterSeq = recipesDao.getUserseqByRecipeseq(dto.getFk_recipeseq());
	    if (recipeWriterSeq != null && !recipeWriterSeq.equals(dto.getFk_userseq())) {
	        String rawContent = dto.getReview_content() != null ? dto.getReview_content() : "";
	       

	        String noticeContents = "내 레시피에 새로운 리뷰가 달렸습니다.\n\n"
	                              + nickname + " : " + rawContent;

	        Map<String, String> paraMap = new HashMap<>();
	        paraMap.put("userseq", String.valueOf(recipeWriterSeq));
	        paraMap.put("recipeseq", String.valueOf(dto.getFk_recipeseq()));
	        paraMap.put("noticeContents", noticeContents);

	        noticesDao.insertCommentToRcpNotice(paraMap);
	    }
		
		
		
		// 총 리뷰 개수 및 긍정 비율 구하기
		Map<String, Object> stats = getReviewStats(dto.getFk_recipeseq());
		System.out.println("stats:" + stats);
        int totalCount = ((Number) stats.get("TOTALCOUNT")).intValue();
        double positiveRate = ((Number) stats.get("POSITIVERATE")).doubleValue();
		
        // 3. 5개, 10개, 15개... 달성 시 DB 커밋 후 비동기 요약 실행
        if (totalCount >= 5 && totalCount % 5 == 0) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    aiReviewService.summarizeReviewsAsync(dto.getFk_recipeseq(), totalCount, positiveRate);
                }
            });
        }
        
		return true;
	}


	// 리뷰 답글 작성하기
	@Override
	public boolean addReviewReply(Map<String, String> paraMap) {
		int n = recipesDao.addReviewReply(paraMap);
	    if (n != 1) {
	        return false;
	    }

	    // 리뷰 정보 갖고오기
	    Map<String, Object> reviewInfo = recipesDao.getReviewInfoForNotice(paraMap.get("reviewseq"));
	    if (reviewInfo != null) {
	        Object userObj = reviewInfo.get("FK_USERSEQ");
	        Object recipeObj = reviewInfo.get("FK_RECIPESEQ");

	        if (userObj != null && recipeObj != null) {
	            String rawContent = paraMap.get("review_reply_content");


	            String noticeContents = "내 리뷰에 작성자 답글이 달렸습니다.\n\n"
	                                  + paraMap.get("writerNick") + " : " + rawContent;

	            Map<String, String> noticeMap = new HashMap<>();
	            noticeMap.put("userseq", String.valueOf(((Number) userObj).longValue()));
	            noticeMap.put("recipeseq", String.valueOf(((Number) recipeObj).longValue()));
	            noticeMap.put("noticeContents", noticeContents);

	            noticesDao.insertCommentToRcpNotice(noticeMap);
	        }
	    }

	    return true;
	}


	// 기존 리뷰 조회하기
	@Override
	public RecipeReviewDTO getReviewBySeq(Long reviewseq) {
		return recipesDao.getReviewBySeq(reviewseq);
	}


	// 리뷰 수정하기
	@Override
	public boolean editReview(RecipeReviewDTO dto) {
		int n = recipesDao.editReview(dto);
		return n == 1 ? true : false;
	}


	// 리뷰 삭제하기
	@Override
	@Transactional
	public boolean deleteReview(String reviewseq) {
		// 삭제 전 해당 리뷰가 속한 레시피 번호 확보
	    RecipeReviewDTO originReview = recipesDao.getReviewBySeq(Long.parseLong(reviewseq));
	    if (originReview == null) {
	        return false;
	    }
	    long fk_recipeseq = originReview.getFk_recipeseq();
		
	    // 리뷰를 삭제
		int n = recipesDao.deleteReview(reviewseq);
		if (n != 1) {
	        return false;
	    }
		
		// 3. 미열람(view_status = 0) 리뷰 알림 삭제
	    String reviewerNick = originReview.getNickname();
	    if (reviewerNick == null) {
	        reviewerNick = recipesDao.getUserNickname(originReview.getFk_userseq());
	    }

	    String rawContent = originReview.getReview_content() != null ? originReview.getReview_content() : "";

	    Map<String, Object> noticeMap = new HashMap<>();
	    noticeMap.put("recipeseq", String.valueOf(fk_recipeseq));
	    noticeMap.put("noticeContents", "내 레시피에 새로운 리뷰가 달렸습니다.\n\n" + reviewerNick + " : " + rawContent);

	    noticesDao.deleteCommentToRcpNotice(noticeMap);

	    // 3-1. 작성자 답글도 달려 있었다면 해당 미열람 답글 알림도 함께 삭제
	    String replyContent = originReview.getReview_reply_content();
	    if (replyContent != null && !replyContent.trim().isEmpty()) {
	        Long recipeWriterSeq = recipesDao.getUserseqByRecipeseq(fk_recipeseq);
	        if (recipeWriterSeq != null) {
	            String recipeWriterNick = recipesDao.getUserNickname(recipeWriterSeq);
	           

	            Map<String, Object> replyNoticeMap = new HashMap<>();
	            replyNoticeMap.put("recipeseq", String.valueOf(fk_recipeseq));
	            replyNoticeMap.put("noticeContents", "내 리뷰에 작성자 답글이 달렸습니다.\n\n" + recipeWriterNick + " : " + replyContent);

	            noticesDao.deleteCommentToRcpNotice(replyNoticeMap);
	        }
	    }
		
		
		// 삭제 후 남은 리뷰 개수 확인 -> 5개 미만이면 기존 AI 요약 데이터 제거
	    int remainingCount = recipesDao.getReviewTotalCount(String.valueOf(fk_recipeseq));
	    if (remainingCount < 5) {
	        recipesDao.deleteReviewSummary(fk_recipeseq); // DELETE FROM tbl_recipe_ai_summary WHERE fk_recipeseq = #{fk_recipeseq}
	    }

	    return true;
	}


	
	//=========================================================================================================
	
	// 총 리뷰 개수 및 긍정 비율 구하기
	private Map<String, Object> getReviewStats(Long fk_recipeseq) {
		Map<String, Object> stats = new HashMap<>();
		int count = recipesDao.getReviewTotalCount(String.valueOf(fk_recipeseq));		
		double rating = recipesDao.getReviewPositiveRate(fk_recipeseq);
		stats.put("TOTALCOUNT", count);
		stats.put("POSITIVERATE", rating);
		return stats;
	}


	
	// 리뷰 요약 갖고오기
	@Override
	public AiReviewSummaryDTO getReviewSummary(String recipeseq) {
		AiReviewSummaryDTO dto = recipesDao.getReviewSummary(recipeseq);
		return dto;
	}









	




	






	

}
