package com.spring.app.recipe.kimkc.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.common.FileManager;
import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.recipe.kimkc.domain.AiReviewSummaryDTO;
import com.spring.app.recipe.kimkc.domain.CookOrderDTO;
import com.spring.app.recipe.kimkc.domain.FinishedImageDTO;
import com.spring.app.recipe.kimkc.domain.IngredientBundleDTO;
import com.spring.app.recipe.kimkc.domain.RecipeCommentDTO;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;
import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;
import com.spring.app.recipe.kimkc.domain.ScrapFolderDTO;
import com.spring.app.recipe.kimkc.service.RecipesService;

import io.jsonwebtoken.lang.Collections;
import lombok.RequiredArgsConstructor;

@Controller
@EnableAsync  // 비동기 실행 활성화
@RequestMapping(value="/kimkc/recipe/")       // value 제거해도 상관 없음
@RequiredArgsConstructor
public class RecipesController {

	private final RecipesService recipesService;
	
	private final FileManager fileManager;
	
	@Value("${file.reviewimage-dir}") // import 시 org.springframework.beans.factory.annotation.Value 로 해야 한다.
	private String reviewimageDir;   // 파일 업로드시 필요한 경로를 잡아주는 것이다. 값은 application.yml 파일에 설정해둔 값을 사용한다는 뜻이다.
	
	
	
	@GetMapping("detail/{recipeseq}")
	public String test(Model model,
						@PathVariable("recipeseq") String recipeseq,
						@AuthenticationPrincipal CustomUserDetails_kth loginuser
						) {
		
		// 숫자가 아닌 값이 URL로 들어온 경우 방어
	    if (!recipeseq.matches("^[0-9]+$")) {
	        model.addAttribute("message", "잘못된 접근입니다.");
	        model.addAttribute("loc", "/"); // 메인이나 목록 페이지로 이동
	        return "msg";
	    }
		
		// 레시피 정보 갖고오기
		RecipeDTO recipe = recipesService.getRecipeDetail(recipeseq);
		
		// 조회된 레시피가 없는 경우 (삭제되었거나 존재하지 않는 번호)
	    if (recipe == null) {
	        model.addAttribute("message", "존재하지 않거나 삭제된 레시피입니다.");
	        model.addAttribute("loc", "javascript:history.back()");
	        return "msg";
	    }
		

		// 작성자 본인 여부 & 관리자 여부 판별
	    boolean isWriter = (loginuser != null && loginuser.getUserseq() == recipe.getFk_userseq());
	    boolean isAdmin = (loginuser != null && loginuser.getAuthorities().stream()
	            .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()) || "ADMIN".equals(auth.getAuthority())));
	    
	    // 작성자나 관리자는 모든 제한(임시저장 or 검수대기 or 유료 레시피)을 통과함
	    boolean hasFullAccess = isWriter || isAdmin;
	    
	    // 게시 상태 검증 ('공개'가 아닌 경우: '임시저장', '검수대기')
	    // -> 멤버십 여부와 상관없이 작성자 본인과 관리자만 열람 가능
	    if (!"공개".equals(recipe.getView_check()) && !hasFullAccess) {
	        model.addAttribute("message", "비공개 또는 검수 중인 레시피입니다.");
	        model.addAttribute("loc", "javascript:history.back()");
	        return "msg";
	    }	
	    
	    // 유료 레시피 검증 ('공개' 상태인 유료 레시피)
	    // -> 작성자, 관리자, 또는 멤버십 활성 회원만 열람 가능
	    if ("유료".equals(recipe.getPaid_check()) && !hasFullAccess) {
	        if (loginuser == null || !recipesService.isMembershipActive(loginuser.getUserseq())) {
	            model.addAttribute("message", "유료 레시피는 멤버십 가입 회원만 열람할 수 있습니다.");
	            model.addAttribute("loc", "javascript:history.back()");
	            return "msg";
	        }
	    }

				

	    
	    
		// 조회수 증가 처리
	    // 레시피가 존재하고  로그인 상태이며  작성자와 로그인 유저가 다를 때
	    if (recipe != null && loginuser != null) {
	        
	        Long loginUserseq = loginuser.getUserseq(); 
	        Long writerUserseq = recipe.getFk_userseq(); 
	        
	        if (writerUserseq != null && loginUserseq != writerUserseq) {
	            recipesService.increaseViewCount(recipeseq);
	            
	            // DTO도 1 증가시키기
	            recipe.setR_views(recipe.getR_views() + 1);
	        }
	    }
		
		
		
		// 레시피 완성 사진 갖고오기
		List<FinishedImageDTO> finishedImgList = recipesService.getFinishedImgList(recipeseq);
		
		// 레시피 요리 순서 갖고오기
		List<CookOrderDTO> cookOrderList = recipesService.getCookOrderList(recipeseq);
		
		// 재료묶음 및 재료 갖고오기
		List<IngredientBundleDTO> ingredientBundleList = recipesService.getIngredientBundleList(recipeseq);
		
		// 레시피 태그 갖고오기
		List<RecipeTagDTO> tagList = recipesService.getTagList(recipeseq);
		
		
		// 리뷰 요약 갖고오기
		AiReviewSummaryDTO reviewSummary = recipesService.getReviewSummary(recipeseq);
		model.addAttribute("reviewSummary", reviewSummary);
		

		
		// 레시피 리뷰 목록 갖고오기
		int pageSize = 5;	// 한 페이지당 5개
		
		// 1) 댓글: 탭에 표시할 전체 댓글(답글 포함) 총 개수만 우선 조회 (목록은 댓글 탭 클릭 시 Ajax 로드)
		int totalCommentCount = recipesService.getAllCommentCount(recipeseq);
		model.addAttribute("commentCount", totalCommentCount);

		
		// 2) 리뷰: 최초 진입 시 1페이지(5개) 목록 + 전체 리뷰 개수 + 총 페이지 수 전달
		Map<String, Object> reviewParaMap = new HashMap<>();
		reviewParaMap.put("recipeseq", recipeseq);
		reviewParaMap.put("offset", 0);
		reviewParaMap.put("size", pageSize);

		// 리뷰 목록 (1페이지)
		List<RecipeReviewDTO> reviewList = recipesService.getReviewList(reviewParaMap);
		
		// 총 리뷰 수
		int totalReviewCount = recipesService.getReviewTotalCount(recipeseq);
		
		// 리뷰 총 페이지 수
		int reviewTotalPage = (int) Math.ceil((double) totalReviewCount / pageSize);

		model.addAttribute("reviewCount", totalReviewCount);
		model.addAttribute("reviewList", reviewList);
		model.addAttribute("reviewTotalPage", reviewTotalPage);

		
		
		// 레시피 스크랩 수 갖고오기
		Long scrapCount = recipesService.getScrapCount(recipeseq);
		
		// 로그인한 유저가 작성자를 팔로우 중인지 검사하기  
		boolean isFollowing = false;
		if(loginuser != null) {
			Map<String, Long> paraMap = new HashMap<>();
			paraMap.put("writer", recipe.getFk_userseq());
			paraMap.put("userseq", loginuser.getUserseq());
			isFollowing = recipesService.getIsFollowing(paraMap);
		}

		
		// 스크랩 여부는 생각좀 해봐야 함
		// 로그인 시에만 레시피를 열람할 것인지, 아니면 비로그인 시에도 열람 가능한지
		boolean isScrapped = false;
		
		
		
		
		model.addAttribute("recipe", recipe);
		model.addAttribute("finishedImgList", finishedImgList);
		model.addAttribute("cookOrderList", cookOrderList);
		model.addAttribute("ingredientBundleList", ingredientBundleList);
		model.addAttribute("tagList", tagList);
		//model.addAttribute("commentList", commentList);
		model.addAttribute("reviewList", reviewList);
		model.addAttribute("scrapCount", scrapCount);
		
		model.addAttribute("isFollowing", isFollowing);
		model.addAttribute("isScrapped", isScrapped);
		
		return "recipe/kimkc/recipe_detail";
	}
	
	
	// =============================================================================================
	
	// 팔로우 등록
	@PostMapping("follow")
	@ResponseBody
	@PreAuthorize("isAuthenticated()")
	public String followWriter(@AuthenticationPrincipal CustomUserDetails_kth loginUser,
	                           @RequestParam("followingUserseq") int followingUserseq) {
	    long followerUserseq = loginUser.getUserseq();
	    if (followerUserseq == followingUserseq) {
	        return "self";
	    }
	    String followerNick = loginUser.getNickname();
	    recipesService.followUser(followerUserseq, followingUserseq, followerNick);
	    return "success";
	}

	
	// 팔로우 해제
	@PostMapping("unfollow")
	@ResponseBody
	@PreAuthorize("isAuthenticated()")
	public String unfollowWriter(@AuthenticationPrincipal CustomUserDetails_kth loginUser,
	                             @RequestParam("followingUserseq") int followingUserseq) {
	    long followerUserseq = loginUser.getUserseq();
	    recipesService.unfollowUser(followerUserseq, followingUserseq);
	    return "success";
	}
	
	
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	// 레시피 노트 가져오기(Ajax)
	@PreAuthorize("isAuthenticated()")
	@GetMapping("note")
	@ResponseBody
	public String getNoteContent(@AuthenticationPrincipal CustomUserDetails_kth loginuser,
								@RequestParam(name="recipeseq") String recipeseq) {
		
		String userseq = String.valueOf(loginuser.getUserseq()); 
		Map<String, String> paraMap = new HashMap<>();
		paraMap.put("userseq", userseq);
		paraMap.put("recipeseq", recipeseq);
		String note = recipesService.getNoteContent(paraMap);
		return note != null ? note : "";
	}
	
	
	// =============================================================================================
	
	// 레시피 노트 수정/작성 하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("writenote")
	@ResponseBody
	public String writeNote(@AuthenticationPrincipal CustomUserDetails_kth loginuser,
							@RequestParam(name="content") String content,
							@RequestParam(name="recipeseq") String recipeseq) {
		
		String userseq = String.valueOf(loginuser.getUserseq()); 
		Map<String, String> paraMap = new HashMap<>();
		paraMap.put("userseq", userseq);
		paraMap.put("recipeseq", recipeseq);
		paraMap.put("content", content);
		int n = recipesService.writeNote(paraMap);
		
		return n == 1 ? "success" : "error";
	}
	
	
	
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	
	// 댓글 목록 갖고오기(Ajax)
	// =========================================================================
	// 2. 댓글 목록 갖고오기 (Ajax 페이징) - 기존 getComments 교체
	// =========================================================================
	@GetMapping("comments")
	@ResponseBody
	public Map<String, Object> getComments(
	        @RequestParam(name = "recipeseq") String recipeseq,
	        @RequestParam(name = "page", defaultValue = "1") int page) {

	    int size = 5;
	    int offset = (page - 1) * size;

	    Map<String, Object> paraMap = new HashMap<>();
	    paraMap.put("recipeseq", recipeseq);
	    paraMap.put("offset", offset);
	    paraMap.put("size", size);

	    List<RecipeCommentDTO> list = recipesService.getCommentList(paraMap);
	    int rootTotalCount = recipesService.getRootCommentTotalCount(recipeseq); // 페이징 블록 계산용 (원글 기준)
	    int allCommentCount = recipesService.getAllCommentCount(recipeseq);       // 탭 숫자 표기용 (원글+답글 전체)
	    int totalPage = (int) Math.ceil((double) rootTotalCount / size);
	    
	    Map<String, Object> result = new HashMap<>();
	    result.put("list", list);
	    result.put("totalCount", allCommentCount);
	    result.put("currentPage", page);
	    result.put("totalPage", totalPage);
	    return result;
	}


	// =========================================================================
	// 3. 리뷰 목록 갖고오기 (Ajax 페이징) - 신규 추가
	// =========================================================================
	@GetMapping("reviews")
	@ResponseBody
	public Map<String, Object> getReviews(
	        @RequestParam(name = "recipeseq") String recipeseq,
	        @RequestParam(name = "page", defaultValue = "1") int page) {

	    int size = 5;
	    int offset = (page - 1) * size;

	    Map<String, Object> paraMap = new HashMap<>();
	    paraMap.put("recipeseq", recipeseq);
	    paraMap.put("offset", offset);
	    paraMap.put("size", size);

	    List<RecipeReviewDTO> list = recipesService.getReviewList(paraMap);
	    int totalCount = recipesService.getReviewTotalCount(recipeseq);
	    int totalPage = (int) Math.ceil((double) totalCount / size);

	    Map<String, Object> result = new HashMap<>();
	    result.put("list", list);
	    result.put("totalCount", totalCount);
	    result.put("currentPage", page);
	    result.put("totalPage", totalPage);
	    return result;
	}
	
	// =============================================================================================
	
	// 1. 일반 댓글 / 답글 등록
	@PostMapping("comment/add")
	@ResponseBody
	public ResponseEntity<String> addComment(
	        @RequestParam("fk_recipeseq") Long fk_recipeseq,
	        @RequestParam(value = "parent_commentseq", required = false) Long parent_commentseq,
	        @RequestParam("comment_content") String comment_content,
	        @AuthenticationPrincipal CustomUserDetails_kth loginuser) {

	    if (loginuser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("unauthorized");
	    }
	    if (comment_content == null || comment_content.trim().isEmpty()) {
	        return ResponseEntity.badRequest().body("empty");
	    }

	    RecipeCommentDTO dto = RecipeCommentDTO.builder()
	            .fk_recipeseq(fk_recipeseq)
	            .fk_userseq(loginuser.getUserseq()) // CustomUserDetails_kth의 회원번호 getter
	            .parent_commentseq(parent_commentseq)
	            .comment_content(comment_content.trim())
	            .build();

	    String writerNick = loginuser.getNickname();
	    
	    boolean ok = recipesService.addRecipeComment(dto, writerNick);
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("fail");
	}

	// =============================================================================================
	
	// 2. 댓글 수정
	@PostMapping("comment/edit")
	@ResponseBody
	public ResponseEntity<String> editComment(
	        @RequestParam("commentseq") Long commentseq,
	        @RequestParam("comment_content") String comment_content,
	        @AuthenticationPrincipal CustomUserDetails_kth loginuser) {

	    if (loginuser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("unauthorized");
	    }
	    if (comment_content == null || comment_content.trim().isEmpty()) {
	        return ResponseEntity.badRequest().body("empty");
	    }

	    RecipeCommentDTO dto = RecipeCommentDTO.builder()
	            .commentseq(commentseq)
	            .fk_userseq(loginuser.getUserseq())
	            .comment_content(comment_content.trim())
	            .build();

	    boolean ok = recipesService.modifyRecipeComment(dto);
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
	}

	// =============================================================================================
	
	// 3. 댓글 삭제
	@PostMapping("comment/delete")
	@ResponseBody
	public ResponseEntity<String> deleteComment(
	        @RequestParam("commentseq") Long commentseq,
	        @AuthenticationPrincipal CustomUserDetails_kth loginuser) {

	    if (loginuser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("unauthorized");
	    }

	    boolean ok = recipesService.removeRecipeComment(commentseq, loginuser.getUserseq());
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
	}
	
	
	
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	// 이미 리뷰를 작성했는지 검사하기
	@PreAuthorize("isAuthenticated()")
	@GetMapping("review/check")
	@ResponseBody	
	public ResponseEntity<String> checkReviewDuplicate(@RequestParam(name="recipeseq") String recipeseq,
            											@AuthenticationPrincipal CustomUserDetails_kth loginuser) {
		
		// 이미 작성한 리뷰가 있으면 "duplicate", 없으면 "ok" 반환
		boolean exists = recipesService.hasWrittenReview(recipeseq, loginuser.getUserseq());
		return ResponseEntity.ok(exists ? "duplicate" : "ok");
	}
	
	
	// ================================================================================================================
	
	// 리뷰 작성하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("review/add")
	@ResponseBody
	public ResponseEntity<String> addReview(@ModelAttribute RecipeReviewDTO dto,
											@AuthenticationPrincipal CustomUserDetails_kth loginuser) {
		
		Long loginUserseq = loginuser.getUserseq();
		dto.setFk_userseq(loginUserseq);
		
		// 이미지 파일이 있다면 업로드 먼저하기
		if (!dto.getReviewImage().isEmpty() && !dto.getReviewImage().isEmpty()) {
			
			try {
				
				byte[] bytes = dto.getReviewImage().getBytes();
				
				String originalFilename = dto.getReviewImage().getOriginalFilename();
				
				String newFilename = fileManager.doFileUpload(bytes, originalFilename, reviewimageDir);
				
				dto.setReview_origin_file_name(originalFilename);
				dto.setReview_file_name(newFilename);
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		String nickname = loginuser.getNickname();
		
		// 리뷰 등록하기
		boolean ok = recipesService.addReview(dto, nickname);
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
		
	}
	
	
	// AI 리뷰 요약 단건 조회 (비동기 생성 완료 폴링용)
	@GetMapping("review/summary")
	@ResponseBody
	public ResponseEntity<?> getReviewSummary(@RequestParam("recipeseq") String recipeseq) {
	    AiReviewSummaryDTO summary = recipesService.getReviewSummary(recipeseq);
	    if (summary == null) {
	        return ResponseEntity.ok(Collections.emptyMap()); // {} 반환 (jQuery JSON 파싱 에러 방지)
	    }
	    return ResponseEntity.ok(summary);
	}
	
	// =============================================================================================
	
	// 리뷰 수정하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("review/edit")
	@ResponseBody
	public ResponseEntity<String> editReview(@ModelAttribute RecipeReviewDTO dto,
											@AuthenticationPrincipal CustomUserDetails_kth loginuser) {
		
		Long loginUserseq = loginuser.getUserseq();
		dto.setFk_userseq(loginUserseq);
		
		// 기존 리뷰 조회 (작성자 본인 확인 및 기존 이미지 파일명 확인용)
	    RecipeReviewDTO originReview = recipesService.getReviewBySeq(dto.getReviewseq());
	    if (originReview == null || !originReview.getFk_userseq().equals(loginUserseq)) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
	    }
	    
	    // 새 이미지 파일이 첨부된 경우 -> 기존 파일 삭제 후 새 파일 업로드
	    if (dto.getReviewImage() != null && !dto.getReviewImage().isEmpty()) {
	        try {
	            if (originReview.getReview_file_name() != null) {
	                fileManager.doFileDelete(originReview.getReview_file_name(), reviewimageDir);
	            }
	            
	            byte[] bytes = dto.getReviewImage().getBytes();
	            String originalFilename = dto.getReviewImage().getOriginalFilename();
	            String newFilename = fileManager.doFileUpload(bytes, originalFilename, reviewimageDir);
	            
	            dto.setReview_origin_file_name(originalFilename);
	            dto.setReview_file_name(newFilename);
	            
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	    // 새 이미지는 없고, 기존 이미지를 'X' 버튼으로 지운 경우 -> 기존 파일 물리 삭제
	    else if (dto.isDeleteImage() && originReview.getReview_file_name() != null) {
	        try {
	            fileManager.doFileDelete(originReview.getReview_file_name(), reviewimageDir);
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	    
	    // 리뷰 수정하기
	    boolean ok = recipesService.editReview(dto);
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
		
	}

	
	// =============================================================================================
	
	// 리뷰 삭제하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("review/delete")
	@ResponseBody
	public ResponseEntity<String> deleteReview(@RequestParam(name="reviewseq") String reviewseq) {
		
		// 기존 리뷰 조회하기
		RecipeReviewDTO originReview = recipesService.getReviewBySeq(Long.parseLong(reviewseq));
		
		// 일단 db에서 삭제하고
		boolean ok = recipesService.deleteReview(reviewseq);
		
		// 첨부 파일이 있었다면 삭제
		if (ok) {
			String fileName = originReview.getReview_file_name();
			
			if (fileName != null && !fileName.isEmpty()) {
                try {
					fileManager.doFileDelete(originReview.getReview_file_name(), reviewimageDir);
				} catch (Exception e) {
					e.printStackTrace();
				}
            }
		}
		
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
	}
	
	
	// =============================================================================================
	
	// 리뷰 답글 작성하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("review/reply/add")
	@ResponseBody
	public ResponseEntity<String> addReviewApply(@RequestParam(name="reviewseq")String reviewseq,
												@RequestParam(name="review_reply_content") String review_reply_content,
												@AuthenticationPrincipal CustomUserDetails_kth loginuser) {
		
		Map<String, String> paraMap = new HashMap<>();
		paraMap.put("reviewseq", reviewseq);
		paraMap.put("review_reply_content", review_reply_content);
		paraMap.put("writerNick", loginuser.getNickname());
		
		// 리뷰 답글 작성하기
		boolean ok = recipesService.addReviewReply(paraMap);
	    return ok ? ResponseEntity.ok("success") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("fail");
	}
	

	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	// 내 스크랩 폴더 목록 조회
	@PreAuthorize("isAuthenticated()")
	@GetMapping("scrap/folders")
	@ResponseBody
	public List<ScrapFolderDTO> getScrapFolders(@AuthenticationPrincipal CustomUserDetails_kth loginuser,
	                                                 @RequestParam("recipeseq") String recipeseq) {
	    Map<String, String> paraMap = new HashMap<>();
	    paraMap.put("userseq", String.valueOf(loginuser.getUserseq()));
	    paraMap.put("recipeseq", recipeseq);
	    return recipesService.getScrapFolderList(paraMap);
	}
	
	// =============================================================================================
	
	
	// 스크랩 폴더에 레시피 담기 / 빼기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("scrap/toggle")
	@ResponseBody
	public String toggleRecipeScrap(@AuthenticationPrincipal CustomUserDetails_kth loginuser,
                                 	@RequestParam("recipeseq") String recipeseq,
                                 	@RequestParam("folderseq") String folderseq) {
		
		Map<String, String> paraMap = new HashMap<>();
	    paraMap.put("userseq", String.valueOf(loginuser.getUserseq()));
	    paraMap.put("recipeseq", recipeseq);
	    paraMap.put("folderseq", folderseq);
	    
	    // added 또는 removed
	    return recipesService.toggleRecipeScrap(paraMap);
		 
	}
	
	
	// =============================================================================================
	
	// 스크랩 폴더 생성하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("scrap/folder/add")
	@ResponseBody
	public String createFolder(@AuthenticationPrincipal CustomUserDetails_kth loginuser,
         						@RequestParam("folderName") String folderName) {
		
		Map<String, String> paraMap = new HashMap<>();
	    paraMap.put("userseq", String.valueOf(loginuser.getUserseq()));
	    paraMap.put("folderName", folderName);
		
	    return recipesService.createFolder(paraMap);
	}
	
	// =============================================================================================
	
	// 스크랩 폴더 삭제하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("scrap/folder/delete")
	@ResponseBody
	public String deleteFolder(@RequestParam("folderseq") String folderseq) {
		String result = recipesService.deleteFolder(folderseq);
		return result;
	}
	
	// =============================================================================================
	
	// 스크랩 폴더명 수정하기
	@PreAuthorize("isAuthenticated()")
	@PostMapping("scrap/folder/edit")
	@ResponseBody
	public String editFolder(@RequestParam("folderseq") String folderseq,
							@RequestParam("foldername") String foldername) {
		String result = recipesService.editFolder(folderseq, foldername);
		return result;
	}
	
}
