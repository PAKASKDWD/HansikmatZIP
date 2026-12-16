package com.spring.app.mypage.kth.controller;

import java.util.HashMap;

import java.util.List;

import java.util.Map;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.web.multipart.MultipartFile;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;

import com.spring.app.mypage.kth.service.MypageService_kth;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.server.PathParam;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DuplicateKeyException;
import com.spring.app.member.kth.service.MemberService_kth;

@Controller
@RequiredArgsConstructor
public class MypageController_kth {
private final MypageService_kth service;

private final MypageSidebar_kth mypageSidebar;

private final MemberService_kth memberEditMailService;

// 포트원 결제 연동 정보
@Value("${portone.store-id}")
private String portoneStoreId;

@Value("${portone.channel-key}")
private String portoneChannelKey;

// 내 활동 조회
@GetMapping("/myActivity")
public String myActivity(
@RequestParam(name = "userseq", defaultValue="-99") String fk_userseq,
Authentication authentication,
HttpServletRequest request,
Model model) {

   String referer = request.getHeader("Referer");
  if(referer == null) {
     return "redirect:/index";
  }

    // 로그인 확인
    if (authentication == null
    || !authentication.isAuthenticated()
    || !(authentication.getPrincipal()
    instanceof CustomUserDetails_kth)) {
        return "redirect:/login";
    }
    // 로그인 회원 정보
    CustomUserDetails_kth principal =
    (CustomUserDetails_kth) authentication.getPrincipal();
    long userseq = principal.getUserseq();
    Long target_userseq;

    // 자기 자신
    if(fk_userseq.equals("-99")) {
       target_userseq = userseq;
       System.out.println("나 자신임 target_userseq:" + target_userseq);
       // 내 userseq
       // 나 자신임 target_userseq:182
    } else {
       // 남이 보는 것
       target_userseq = Long.parseLong(fk_userseq);
       System.out.println("나 아님 target_userseq:" + target_userseq);
       // 남의 userseq

    }

    if(userseq != target_userseq) {

       boolean ismy = false;
       String sort = request.getParameter("sort");
       String searchWord = request.getParameter("searchWord");
        String str_currentShowPageNo = request.getParameter("currentShowPageNo");
        String view_check = "공개";

        // 정렬 기본값
        if (!"views".equals(sort)) {
            sort = "latest";
        }
        // 검색어 기본값
        if (searchWord == null) {
            searchWord = "";
        }
        searchWord = searchWord.trim();

        // 2. 페이징 기본 설정
        int sizePerPage = 5;
        int blockSize = 5;
        int currentShowPageNo = 1;
        try {
            if (str_currentShowPageNo != null) {
                currentShowPageNo =
                Integer.parseInt(str_currentShowPageNo);
            }
        } catch (NumberFormatException e) {
            currentShowPageNo = 1;
        }

        // 3. 조회 조건 Map
        Map<String, Object> paraMap = new HashMap<>();
        paraMap.put("userseq", fk_userseq);
        paraMap.put("view_check", view_check);
        paraMap.put("sort", sort);
        paraMap.put("searchWord", searchWord);

        int totalCount = service.getMyRecipeTotalCount(paraMap);

        // 전체 페이지 수 계산
        int totalPage =
        (int) Math.ceil((double) totalCount / sizePerPage);
        // 비정상적인 페이지 번호 방지
        if (currentShowPageNo < 1) {
            currentShowPageNo = 1;
        }
        if (currentShowPageNo > Math.max(1, totalPage)) {
            currentShowPageNo = Math.max(1, totalPage);
        }
        // 5. 조회 시작 행 / 마지막 행
        int startRno =
        ((currentShowPageNo - 1) * sizePerPage) + 1;
        int endRno =
        startRno + sizePerPage - 1;
        paraMap.put("startRno", startRno);
        paraMap.put("endRno", endRno);

        List<Map<String, Object>> myRecipes = service.getMyRecipes(paraMap);

        // 게시 상태별 레시피 개수 조회
        Map<String, Object> recipeCounts = service.getMyRecipeCounts(Long.parseLong(fk_userseq));

        // 7. 페이지바 시작 / 마지막 번호
        int startPage =
        ((currentShowPageNo - 1) / blockSize)
        * blockSize + 1;

        int endPage = Math.min(startPage + blockSize - 1, totalPage);

        model.addAttribute("myRecipes", myRecipes);
        model.addAttribute("recipeCounts", recipeCounts);
        model.addAttribute("sort", sort);
        model.addAttribute("searchWord", searchWord);
        model.addAttribute("tab", "recipe");
        model.addAttribute("status", "public");
        model.addAttribute("target_userseq",target_userseq);
        // 페이징 정보
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("currentShowPageNo", currentShowPageNo);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("ismy",ismy);

        // 기존 마이페이지 사이드바 정보
        mypageSidebar.setSidebarInfo(model, target_userseq);
       return "mypage/kth/myActivity";
    } // end of if(userseq != Long.parseLong(fk_userseq)) {

    boolean ismy = true;

    // 1. 조회 조건
    String tab = request.getParameter("tab");
    long folderseq = 0;
    try {
        String value = request.getParameter("folderseq");
        if (value != null) folderseq = Math.max(0, Long.parseLong(value));
    } catch (NumberFormatException e) {
        folderseq = 0;
    }
    String status = request.getParameter("status");
    String sort = request.getParameter("sort");
    String searchWord = request.getParameter("searchWord");
    String str_currentShowPageNo =
    request.getParameter("currentShowPageNo");
    // 활동 탭 기본값
    if (tab == null ||
    !List.of("recipe", "review", "comment", "scrap")
    .contains(tab)) {
        tab = "recipe";
    }
    // 작성한 활동 / 받은 활동 구분
    String activityType = request.getParameter("activityType");
    if (!"received".equals(activityType)) {
        activityType = "written";
    }
    // 게시 상태 기본값
    if (status == null ||
    !List.of("public", "draft", "pending")
    .contains(status)) {
        status = "public";
    }
    String view_check;
    switch (status) {
        case "draft":
        view_check = "임시저장";
        break;
        case "pending":
        view_check = "검수대기";
        break;
        default:
        view_check = "공개";
    }
    // 정렬 기본값
    if (!"views".equals(sort)) {
        sort = "latest";
    }
    // 검색어 기본값
    if (searchWord == null) {
        searchWord = "";
    }
    searchWord = searchWord.trim();
    // 2. 페이징 기본 설정
    int sizePerPage = 5;
    int blockSize = 5;
    int currentShowPageNo = 1;
    try {
        if (str_currentShowPageNo != null) {
            currentShowPageNo =
            Integer.parseInt(str_currentShowPageNo);
        }
    } catch (NumberFormatException e) {
        currentShowPageNo = 1;
    }
    // 3. 조회 조건 Map
    Map<String, Object> paraMap = new HashMap<>();
    paraMap.put("userseq", userseq);
    paraMap.put("view_check", view_check);
    paraMap.put("sort", sort);
    paraMap.put("searchWord", searchWord);
    paraMap.put("activityType", activityType);
    List<Map<String, Object>> scrapFolders = List.of();
    Map<String, Object> scrapFolder = null;
    if ("scrap".equals(tab)) {
        service.createDefaultScrapFolder(userseq);
        scrapFolders = service.getScrapFolders(userseq);
        if (folderseq > 0) {
            paraMap.put("folderseq", folderseq);
            scrapFolder = service.getScrapFolder(paraMap);
            if (scrapFolder == null) {
                folderseq = 0;
                paraMap.remove("folderseq");
            }
        }
    } else {
        folderseq = 0;
    }
    // 4. 활동 탭별 전체 데이터 개수 조회
    int totalCount = 0;
    switch (tab) {
        case "recipe":
        totalCount =
        service.getMyRecipeTotalCount(paraMap);
        break;
        case "review":
        totalCount =
        service.getMyReviewTotalCount(paraMap);
        break;
        case "comment":
        totalCount =
        service.getMyCommentTotalCount(paraMap);
        break;
        case "scrap":
        if (folderseq > 0) totalCount = service.getScrapRecipeTotalCount(paraMap);
        break;
    }
    // 전체 페이지 수 계산
    int totalPage =
    (int) Math.ceil((double) totalCount / sizePerPage);
    // 비정상적인 페이지 번호 방지
    if (currentShowPageNo < 1) {
        currentShowPageNo = 1;
    }
    if (currentShowPageNo > Math.max(1, totalPage)) {
        currentShowPageNo = Math.max(1, totalPage);
    }
    // 5. 조회 시작 행 / 마지막 행
    int startRno =
    ((currentShowPageNo - 1) * sizePerPage) + 1;
    int endRno =
    startRno + sizePerPage - 1;
    paraMap.put("startRno", startRno);
    paraMap.put("endRno", endRno);
    // 6. 활동 탭별 목록 조회
    List<Map<String, Object>> myRecipes = List.of();
    List<Map<String, Object>> myReviews = List.of();
    List<Map<String, Object>> myComments = List.of();
    List<Map<String, Object>> scrapRecipes = List.of();
    switch (tab) {
        case "recipe":
        myRecipes =
        service.getMyRecipes(paraMap);
        break;
        case "review":
        myReviews =
        service.getMyReviews(paraMap);
        break;
        case "comment":
        myComments =
        service.getMyComments(paraMap);
        break;
        case "scrap":
        if (folderseq > 0) scrapRecipes = service.getScrapRecipes(paraMap);
        break;
    }
    // 게시 상태별 레시피 개수 조회
    Map<String, Object> recipeCounts =
    service.getMyRecipeCounts(userseq);
    // 현재 탭의 작성한 활동 / 받은 활동 건수
    Map<String, Object> commentCounts = "comment".equals(tab)
    ? service.getMyCommentCounts(userseq) : Map.of();
    Map<String, Object> reviewCounts = "review".equals(tab)
    ? service.getMyReviewCounts(userseq) : Map.of();
    // 7. 페이지바 시작 / 마지막 번호
    int startPage =
    ((currentShowPageNo - 1) / blockSize)
    * blockSize + 1;
    int endPage =
    Math.min(startPage + blockSize - 1, totalPage);
    // 8. Model 전달
    // 활동 탭별 조회 결과
    model.addAttribute("myRecipes", myRecipes);
    model.addAttribute("myReviews", myReviews);
    model.addAttribute("myComments", myComments);
    model.addAttribute("folderseq", folderseq);
    model.addAttribute("scrapFolders", scrapFolders);
    model.addAttribute("scrapFolder", scrapFolder);
    model.addAttribute("scrapRecipes", scrapRecipes);
    // 게시 상태별 레시피 개수
    model.addAttribute("recipeCounts", recipeCounts);
    model.addAttribute("activityType", activityType);
    model.addAttribute("commentCounts", commentCounts);
    model.addAttribute("reviewCounts", reviewCounts);
    // 현재 활동 탭 및 조회 조건
    model.addAttribute("tab", tab);
    model.addAttribute("status", status);
    model.addAttribute("sort", sort);
    model.addAttribute("searchWord", searchWord);
    // 페이징 정보
    model.addAttribute("totalCount", totalCount);
    model.addAttribute("totalPage", totalPage);
    model.addAttribute("currentShowPageNo", currentShowPageNo);
    model.addAttribute("startPage", startPage);
    model.addAttribute("endPage", endPage);

    model.addAttribute("ismy",ismy);
    // 기존 마이페이지 사이드바 정보
    mypageSidebar.setSidebarInfo(authentication, model);
    return "mypage/kth/myActivity";
}

// 스크랩 요청의 로그인 회원 확인
private CustomUserDetails_kth scrapPrincipal(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()
    || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {
        return null;
    }
    return (CustomUserDetails_kth) authentication.getPrincipal();
}

// 스크랩 폴더 생성
@PostMapping("/mypage/scrap/folder/create")
@ResponseBody
public ResponseEntity<?> createScrapFolder(@RequestParam("folderName") String folderName,
Authentication authentication) {
    CustomUserDetails_kth principal = scrapPrincipal(authentication);
    if (principal == null) return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
    folderName = folderName.trim();
    if (folderName.isEmpty() || folderName.length() > 20 || "보따리".equals(folderName)) {
        return ResponseEntity.badRequest().body(Map.of("message", "폴더명은 1~20자이며 보따리는 사용할 수 없습니다."));
    }
    int count = service.createScrapFolder(Map.of("userseq", principal.getUserseq(), "folderName", folderName));
    if (count == 0) return ResponseEntity.status(409).body(Map.of("message", "이미 존재하는 폴더입니다."));
    return ResponseEntity.ok(Map.of("success", true));
}

// 스크랩 폴더 삭제 (기본 폴더 제외, 소유권은 Mapper에서 확인)
@PostMapping("/mypage/scrap/folder/delete")
@ResponseBody
public ResponseEntity<?> deleteScrapFolder(@RequestParam("folderseq") long folderseq,
Authentication authentication) {
    CustomUserDetails_kth principal = scrapPrincipal(authentication);
    if (principal == null) return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
    if (folderseq <= 0) return ResponseEntity.badRequest().body(Map.of("message", "잘못된 폴더 번호입니다."));
    int count = service.deleteScrapFolder(Map.of("userseq", principal.getUserseq(), "folderseq", folderseq));
    if (count == 0) return ResponseEntity.status(404).body(Map.of("message", "삭제할 수 있는 폴더가 없습니다."));
    return ResponseEntity.ok(Map.of("success", true));
}

// 폴더 내 개별 스크랩 삭제
@PostMapping("/mypage/scrap/recipe/delete")
@ResponseBody
public ResponseEntity<?> deleteScrapRecipe(@RequestParam("folderseq") long folderseq,
@RequestParam("recipeseq") long recipeseq, Authentication authentication) {
    CustomUserDetails_kth principal = scrapPrincipal(authentication);
    if (principal == null) return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
    if (folderseq <= 0 || recipeseq <= 0) return ResponseEntity.badRequest().body(Map.of("message", "잘못된 번호입니다."));
    int count = service.deleteScrapRecipe(Map.of("userseq", principal.getUserseq(), "folderseq", folderseq, "recipeseq", recipeseq));
    if (count == 0) return ResponseEntity.status(404).body(Map.of("message", "삭제할 스크랩이 없습니다."));
    return ResponseEntity.ok(Map.of("success", true));
}

// 프로필 사진 등록 및 변경
@PostMapping("/mypage/profile/upload")
@ResponseBody
public ResponseEntity<?> uploadProfile(
@RequestParam("profileImage") MultipartFile profileImage,
Authentication authentication) {
    // 로그인 회원 확인
    if (authentication == null
    || !authentication.isAuthenticated()
    || !(authentication.getPrincipal()
    instanceof CustomUserDetails_kth)) {
        return ResponseEntity.status(401)
        .body(Map.of("message", "로그인이 필요합니다."));
    }
    CustomUserDetails_kth principal =
    (CustomUserDetails_kth) authentication.getPrincipal();
    long userseq = principal.getUserseq();
    try {
        String profileFilename =
        service.uploadProfile(userseq, profileImage);
        return ResponseEntity.ok(Map.of(
        "success", true,
        "profileFilename", profileFilename
        ));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
        .body(Map.of("message", e.getMessage()));
    } catch (Exception e) {
        return ResponseEntity.internalServerError()
        .body(Map.of(
        "message", "프로필 사진 저장에 실패했습니다."
        ));
    }
}

// 기본 프로필로 변경
@PostMapping("/mypage/profile/delete")
@ResponseBody
public ResponseEntity<?> deleteProfile(
Authentication authentication) {
    // 로그인 회원 확인
    if (authentication == null
    || !authentication.isAuthenticated()
    || !(authentication.getPrincipal()
    instanceof CustomUserDetails_kth)) {
        return ResponseEntity.status(401)
        .body(Map.of("message", "로그인이 필요합니다."));
    }
    CustomUserDetails_kth principal =
    (CustomUserDetails_kth) authentication.getPrincipal();
    long userseq = principal.getUserseq();
    try {
        service.deleteProfile(userseq);
        return ResponseEntity.ok(
        Map.of("success", true));
    } catch (Exception e) {
        return ResponseEntity.internalServerError()
        .body(Map.of(
        "message", "프로필 사진 삭제에 실패했습니다."
        ));
    }
}

// 소개글 등록 및 수정
@PostMapping("/mypage/summary/update")
@ResponseBody
public ResponseEntity<?> updateSummary(
@RequestParam("summary") String summary,
Authentication authentication) {
    // 로그인 회원 확인
    if (authentication == null
    || !authentication.isAuthenticated()
    || !(authentication.getPrincipal()
    instanceof CustomUserDetails_kth)) {
        return ResponseEntity.status(401)
        .body(Map.of("message", "로그인이 필요합니다."));
    }
    CustomUserDetails_kth principal =
    (CustomUserDetails_kth) authentication.getPrincipal();
    try {
        String savedSummary =
        service.updateSummary(principal.getUserseq(), summary);
        return ResponseEntity.ok(Map.of(
        "success", true,
        "summary", savedSummary
        ));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
        .body(Map.of("message", e.getMessage()));
    } catch (Exception e) {
        return ResponseEntity.internalServerError()
        .body(Map.of(
        "message", "소개글 저장에 실패했습니다."
        ));
    }
}

// 멤버십 조회
@GetMapping("/membership")
public String membership(Authentication authentication,
        Model model, HttpSession session) {

    // 로그인 여부 확인
    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
                    instanceof CustomUserDetails_kth)) {

        return "redirect:/login";
    }

    // 로그인 회원 정보
    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

    // 멤버십 정보 조회
    Map<String, Object> membership =
            service.getMembership(userseq);

    // 멤버십 상태 기본값
    String membershipStatus = "FREE";
    String membershipDate = "";

    if (membership != null) {

        membershipStatus =
                String.valueOf(membership.get("membershipStatus"));

        membershipDate =
                String.valueOf(membership.get("membershipDate"));
    }

    // 멤버십 정보 전달
    model.addAttribute("membershipStatus", membershipStatus);
    model.addAttribute("membershipDate", membershipDate);

    // 공통 사이드바 회원 정보
    mypageSidebar.setSidebarInfo(authentication, model);
    model.addAttribute("portoneStoreId", portoneStoreId);
    model.addAttribute("portoneChannelKey", portoneChannelKey);
    model.addAttribute("portoneCustomerId", "member_" + userseq);

    // 서버에서 빌링키 발급 요청 ID 생성
    String issueId = "membership_" + UUID.randomUUID();

    // 세션에 발급 요청 정보 저장
    session.setAttribute("membershipIssueId", issueId);
    session.setAttribute("membershipIssueUserseq", userseq);

    // HTML에 발급 요청 ID 전달
    model.addAttribute("portoneIssueId", issueId);

    return "mypage/kth/membership";
}

// 멤버십 구독 신청
@PostMapping("/mypage/membership/subscribe")
@ResponseBody
public ResponseEntity<?> subscribeMembership(
        @RequestBody Map<String, String> requestBody,
        Authentication authentication,
        HttpSession session) {

    // 로그인 여부 확인
    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
                    instanceof CustomUserDetails_kth)) {

        return ResponseEntity.status(401)
                .body(Map.of("message", "로그인이 필요합니다."));
    }

    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

    String billingKey = requestBody.get("billingKey");

    if (billingKey == null || billingKey.isBlank()) {

        return ResponseEntity.badRequest()
                .body(Map.of("message",
                        "카드 등록 정보가 없습니다."));
    }

    // 세션에 저장된 발급 요청 정보
    String issueId =
            (String) session.getAttribute("membershipIssueId");

    Long issueUserseq =
            (Long) session.getAttribute("membershipIssueUserseq");

    if (issueId == null
            || issueUserseq == null
            || issueUserseq.longValue() != userseq) {

        return ResponseEntity.badRequest()
                .body(Map.of("message",
                        "유효하지 않은 멤버십 구독 요청입니다."));
    }

    try {

        // 최초 결제 및 멤버십 DB 저장
        service.subscribeMembership(
                userseq, billingKey, issueId);

        // 사용 완료된 발급 요청 정보 제거
        session.removeAttribute("membershipIssueId");
        session.removeAttribute("membershipIssueUserseq");

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "PLUS 멤버십 구독이 완료되었습니다."
        ));

    } catch (IllegalStateException e) {

        return ResponseEntity.status(409)
                .body(Map.of("message", e.getMessage()));

    } catch (Exception e) {

        return ResponseEntity.internalServerError()
                .body(Map.of("message",
                        "멤버십 처리 중 오류가 발생했습니다. "
                        + "재결제하지 말고 관리자에게 문의해주세요."));
    }
}

// 멤버십 무료 전환 신청
@PostMapping("/mypage/membership/cancel")
@ResponseBody
public ResponseEntity<?> cancelMembership(
        Authentication authentication) {

    // 로그인 여부 확인
    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
                    instanceof CustomUserDetails_kth)) {

        return ResponseEntity.status(401)
                .body(Map.of("message", "로그인이 필요합니다."));
    }

    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

    int n = service.cancelMembership(userseq);

    if (n == 0) {

        return ResponseEntity.status(409)
                .body(Map.of(
                    "message", "전환 가능한 멤버십이 없습니다."
                ));
    }

    return ResponseEntity.ok(Map.of(
        "success", true,
        "membershipStatus", "CANCEL_PENDING"
    ));
}

// 노트 페이지 조회
@GetMapping("/note")
public String note(Authentication authentication, Model model) {

    // 로그인 여부 확인
    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
                    instanceof CustomUserDetails_kth)) {

        return "redirect:/login";
    }

    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

    // 내가 작성한 노트 목록 조회
    List<Map<String, Object>> notes =
            service.getMyNotes(userseq);

    model.addAttribute("notes", notes);

    // 공통 사이드바 회원 정보
    mypageSidebar.setSidebarInfo(authentication, model);

    return "mypage/kth/note";
}

// 노트 수정
@PostMapping("/mypage/note/update")
@ResponseBody
public ResponseEntity<?> updateNote(
        Authentication authentication,
        @RequestParam("recipeseq") long recipeseq,
        @RequestParam("content") String content) {

    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
                    instanceof CustomUserDetails_kth)) {

        return ResponseEntity.status(401)
                .body(Map.of("message", "로그인이 필요합니다."));
    }

    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

    try {

        int n = service.updateNote(userseq, recipeseq, content);

        if (n != 1) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "수정할 노트가 없습니다."));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "노트가 수정되었습니다."
        ));

    } catch (IllegalArgumentException e) {

        return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));

    } catch (Exception e) {

        return ResponseEntity.internalServerError()
                .body(Map.of("message", "노트 수정에 실패했습니다."));
    }
}

// 노트 삭제
@PostMapping("/mypage/note/delete")
@ResponseBody
public ResponseEntity<?> deleteNote(
        Authentication authentication,
        @RequestParam("recipeseq") long recipeseq) {

    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
                    instanceof CustomUserDetails_kth)) {

        return ResponseEntity.status(401)
                .body(Map.of("message", "로그인이 필요합니다."));
    }

    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

    try {

        int n = service.deleteNote(userseq, recipeseq);

        if (n != 1) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "삭제할 노트가 없습니다."));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "노트가 삭제되었습니다."
        ));

    } catch (Exception e) {

        return ResponseEntity.internalServerError()
                .body(Map.of("message", "노트 삭제에 실패했습니다."));
    }
}

private long editUser(Authentication auth) {
    if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails_kth principal))
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
    return principal.getUserseq();
}

// 회원정보 수정 페이지에 표시할 기존 회원정보 조회하기
@GetMapping("/memberEdit")
public String memberEdit(Authentication auth, Model model) {
    if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails_kth principal))
        return "redirect:/login";
    Map<String,Object> member = service.getMemberEditInfo(principal.getUserseq());
    if (member == null) return "redirect:/index";
    model.addAttribute("member", member);
    return "mypage/kth/memberEdit";
}

//닉네임 중복확인
@PostMapping("/mypage/memberEdit/nicknameCheck")
@ResponseBody
public Map<String,Boolean> editNicknameCheck(Authentication auth, @RequestParam("nickname") String nickname) {
    return Map.of("isExists", service.editNicknameExists(editUser(auth), nickname));
}

//이메일 중복확인
@PostMapping("/mypage/memberEdit/emailCheck")
@ResponseBody
public Map<String,Boolean> editEmailCheck(Authentication auth, @RequestParam("email") String email) {
    long id = editUser(auth);
    if (Boolean.TRUE.equals(service.getMemberEditInfo(id).get("socialMember"))) return Map.of("isExists", true);
    return Map.of("isExists", service.editEmailExists(id, email));
}

private record EditEmailAuth(long userseq, String email, String code, long expires, int attempts, boolean verified) {}

//이메일 인증
@PostMapping("/mypage/memberEdit/sendEmail")
@ResponseBody
public Map<String,Boolean> editSendEmail(Authentication auth, @RequestParam String email, HttpSession session) {
    long id = editUser(auth);
    email = email.trim();
    Map<String,Object> member = service.getMemberEditInfo(id);
    if (member == null || Boolean.TRUE.equals(member.get("socialMember")) || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length() > 127 || service.editEmailExists(id,email)) return Map.of("success",false);
    synchronized(session) {
        long now = System.currentTimeMillis();
        Long last = (Long) session.getAttribute("editEmailLastSent");
        if (last != null && now-last < 60000L) return Map.of("success",false);
        session.removeAttribute("editEmailAuth");
        session.setAttribute("editEmailLastSent",now);
        try {
            String code = memberEditMailService.sendEmail(email);
            session.setAttribute("editEmailAuth",new EditEmailAuth(id,email,code,System.currentTimeMillis()+300000L,0,false));
            return Map.of("success",true);
        } catch (Exception e) { return Map.of("success",false); }
    }
}

@PostMapping("/mypage/memberEdit/verifyEmail")
@ResponseBody
public Map<String,Boolean> editVerifyEmail(Authentication auth, @RequestParam("email") String email,
      @RequestParam("certificationCode") String certificationCode, HttpSession session) {
    long id = editUser(auth);
    synchronized(session) {
        EditEmailAuth a = (EditEmailAuth) session.getAttribute("editEmailAuth");
        if (a == null || a.userseq()!=id || a.verified() || a.expires()<=System.currentTimeMillis() || a.attempts()>=5) return Map.of("success",false);
        boolean ok = a.email().equals(email.trim()) && a.code().equals(certificationCode);
        session.setAttribute("editEmailAuth",new EditEmailAuth(id,a.email(),ok?"":a.code(),ok?System.currentTimeMillis()+300000L:a.expires(),a.attempts()+1,ok));
        return Map.of("success",ok);
    }
}
// 수정한 회원정보를 DB에 저장하기
@PostMapping("/mypage/memberEdit/update")
@ResponseBody
public ResponseEntity<?> editUpdate(Authentication auth, @RequestParam Map<String,String> fields, HttpSession session) {
    long id = editUser(auth);
    synchronized(session) {
        EditEmailAuth a = (EditEmailAuth) session.getAttribute("editEmailAuth");
        String verified = a != null && a.userseq()==id && a.verified() && a.expires()>System.currentTimeMillis() ? a.email() : null;
        try {
            service.updateMemberEdit(id,fields,verified);
            session.removeAttribute("editEmailAuth");
            return ResponseEntity.ok(Map.of("success",true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message",e.getMessage()));
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409).body(Map.of("message","이미 사용 중인 회원정보입니다."));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message","회원정보 수정에 실패했습니다."));
        }
    }
}

}