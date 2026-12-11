package com.spring.app.mypage.kth.controller;

import java.util.HashMap;

import java.util.List;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.web.multipart.MultipartFile;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;

import com.spring.app.mypage.kth.service.MypageService_kth;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class MypageController_kth {
    @Autowired
    private MypageService_kth service;

    @Autowired
    private MypageSidebar_kth mypageSidebar;

    // 내 활동 조회
    @GetMapping("/myActivity")
    public String myActivity(
    Authentication authentication,
    HttpServletRequest request,
    Model model) {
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
    public String membership(
    Authentication authentication,
    Model model) {
        // 로그인 여부 확인
        if (authentication == null
        || !authentication.isAuthenticated()
        || !(authentication.getPrincipal()
        instanceof CustomUserDetails_kth)) {
            return "redirect:/login";
        }
        // 공통 사이드바 회원 정보
        mypageSidebar.setSidebarInfo(authentication, model);
        return "mypage/kth/membership";
    }

}
