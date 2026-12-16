package com.spring.app.mypage.kth.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.mypage.kth.service.MypageService_kth;
import com.spring.app.index.kth.service.IndexService_kth;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MypageSidebar_kth {


private final MypageService_kth service;
private final IndexService_kth indexService;

// 마이페이지 공통 사이드바 정보 조회
public void setSidebarInfo(Authentication authentication, Model model) {

    model.addAttribute("activeEvents", indexService.getActiveEvents());

    if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal() instanceof CustomUserDetails_kth)) {
        return;
    }

    CustomUserDetails_kth principal =
            (CustomUserDetails_kth) authentication.getPrincipal();

    long userseq = principal.getUserseq();

	 // 본인 마이페이지 여부
	 model.addAttribute("ismy", true);

    model.addAttribute("nickname", principal.getNickname());
    model.addAttribute("profileFilename", service.getProfileFilename(userseq));
    model.addAttribute("summary", service.getSummary(userseq));
    model.addAttribute("recipeCount", service.getRecipeCount(userseq));
    model.addAttribute("followerCount", service.getFollowerCount(userseq));
    model.addAttribute("followingCount", service.getFollowingCount(userseq));

}

// 다른 회원의 사이드바 정보 조회
public void setSidebarInfo(Model model, Long target_userseq) {

    model.addAttribute("activeEvents", indexService.getActiveEvents());
 
	// 다른 회원의 마이페이지 조회
	model.addAttribute("ismy", false);
    model.addAttribute("nickname", service.getNickname(target_userseq));
    model.addAttribute("profileFilename", service.getProfileFilename(target_userseq));
    model.addAttribute("summary", service.getSummary(target_userseq));
    model.addAttribute("recipeCount", service.getRecipeCount(target_userseq));
    model.addAttribute("followerCount", service.getFollowerCount(target_userseq));
    model.addAttribute("followingCount", service.getFollowingCount(target_userseq));

}


}