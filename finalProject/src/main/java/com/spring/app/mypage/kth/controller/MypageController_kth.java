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

@Controller
public class MypageController_kth {

    @Autowired
    private MypageService_kth service;
    
    @Autowired
    private MypageSidebar_kth mypageSidebar;


    // 내 활동 페이지
    @GetMapping("/myActivity")
    public String mypage(Authentication authentication, Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {
            return "redirect:/login";
        }

        // 공통 사이드바 회원 정보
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