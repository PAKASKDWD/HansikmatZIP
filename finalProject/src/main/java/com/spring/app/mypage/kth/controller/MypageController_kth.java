package com.spring.app.mypage.kth.controller;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MypageController_kth {

    @Autowired
    private MypageService_kth service;
    
    @Autowired
    private MypageSidebar_kth mypageSidebar;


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


        // ================================
        // 1. 조회 조건
        // ================================

        String status = request.getParameter("status");
        String sort = request.getParameter("sort");
        String searchWord = request.getParameter("searchWord");

        String str_currentShowPageNo =
            request.getParameter("currentShowPageNo");


        // 게시 상태 기본값
        if (status == null ||
            !List.of("public", "draft", "pending").contains(status)) {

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


        // ================================
        // 2. 페이징 기본 설정
        // ================================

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


        // ================================
        // 3. 조회 조건 Map
        // ================================

        Map<String, Object> paraMap = new HashMap<>();

        paraMap.put("userseq", userseq);
        paraMap.put("view_check", view_check);
        paraMap.put("sort", sort);
        paraMap.put("searchWord", searchWord);


        // ================================
        // 4. 전체 데이터 개수 조회
        // ================================

        int totalCount =
            service.getMyRecipeTotalCount(paraMap);

        int totalPage =
            (int) Math.ceil((double) totalCount / sizePerPage);


        // 비정상적인 페이지 번호 방지
        if (currentShowPageNo < 1) {

            currentShowPageNo = 1;
        }

        if (currentShowPageNo > Math.max(1, totalPage)) {

            currentShowPageNo = Math.max(1, totalPage);
        }


        // ================================
        // 5. 조회 시작 행 / 마지막 행
        // ================================

        int startRno =
            ((currentShowPageNo - 1) * sizePerPage) + 1;

        int endRno =
            startRno + sizePerPage - 1;

        paraMap.put("startRno", startRno);
        paraMap.put("endRno", endRno);


        // ================================
        // 6. 레시피 목록 조회
        // ================================

        List<Map<String, Object>> myRecipes =
            service.getMyRecipes(paraMap);


        // 게시 상태별 개수 조회
        Map<String, Object> recipeCounts =
            service.getMyRecipeCounts(userseq);


        // ================================
        // 7. 페이지바 시작 / 마지막 번호
        // ================================

        int startPage =
            ((currentShowPageNo - 1) / blockSize)
            * blockSize + 1;

        int endPage =
            Math.min(startPage + blockSize - 1, totalPage);


        // ================================
        // 8. Model 전달
        // ================================

        model.addAttribute("myRecipes", myRecipes);
        model.addAttribute("recipeCounts", recipeCounts);

        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        model.addAttribute("searchWord", searchWord);

        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("currentShowPageNo", currentShowPageNo);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);


        // 기존 마이페이지 사이드바 정보
        mypageSidebar.setSidebarInfo(authentication, model);


        return "mypage/kth/myActivity";
    }

    // 프로필 사진 등록 및 변경
    @PostMapping("/mypage/profile/upload")
    @ResponseBody
    public ResponseEntity<?> uploadProfile(
            @RequestParam("profileImage") MultipartFile profileImage,
            Authentication authentication) {

        // 로그인 회원 확인
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {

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
                    .body(Map.of("message", "프로필 사진 저장에 실패했습니다."));
        }
    }


    // 기본 프로필로 변경
    @PostMapping("/mypage/profile/delete")
    @ResponseBody
    public ResponseEntity<?> deleteProfile(
            Authentication authentication) {

        // 로그인 회원 확인
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "로그인이 필요합니다."));
        }

        CustomUserDetails_kth principal =
                (CustomUserDetails_kth) authentication.getPrincipal();

        long userseq = principal.getUserseq();

        try {

            service.deleteProfile(userseq);

            return ResponseEntity.ok(Map.of("success", true));

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "프로필 사진 삭제에 실패했습니다."));
        }
    }
    
    
    
    // 소개글 등록 및 수정
    @PostMapping("/mypage/summary/update")
    @ResponseBody
    public ResponseEntity<?> updateSummary(
            @RequestParam("summary") String summary,
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {
            return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
        }
        CustomUserDetails_kth principal = (CustomUserDetails_kth) authentication.getPrincipal();
        try {
            String savedSummary = service.updateSummary(principal.getUserseq(), summary);
            return ResponseEntity.ok(Map.of("success", true, "summary", savedSummary));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "소개글 저장에 실패했습니다."));
        }
    }
    
    
 // 멤버십 조회
    @GetMapping("/membership")
    public String membership(Authentication authentication, Model model) {

        // 로그인 여부 확인
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {

            return "redirect:/login";
        }

        // 공통 사이드바 회원 정보
        mypageSidebar.setSidebarInfo(authentication, model);

        return "mypage/kth/membership";
    }
    
     
}