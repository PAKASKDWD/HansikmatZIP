package com.spring.app.mypage.kth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.mypage.kth.service.MypageService_kth;
import com.spring.app.index.kth.service.IndexService_kth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;

@Component
public class MypageSidebar_kth {
	

    @Autowired
    private MypageService_kth service;
    
    @Autowired
    private IndexService_kth indexService;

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

        model.addAttribute("nickname", principal.getNickname());
        model.addAttribute("profileFilename", service.getProfileFilename(userseq));
        model.addAttribute("summary", service.getSummary(userseq));
        model.addAttribute("recipeCount", service.getRecipeCount(userseq));
        model.addAttribute("followerCount", service.getFollowerCount(userseq));
        model.addAttribute("followingCount", service.getFollowingCount(userseq));
        
        
    }
}