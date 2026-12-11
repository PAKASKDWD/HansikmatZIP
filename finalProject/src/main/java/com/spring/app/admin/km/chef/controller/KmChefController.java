package com.spring.app.admin.km.chef.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.admin.km.chef.service.KmChefService;
import com.spring.app.member.kth.domain.CustomUserDetails_kth;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/km/")
public class KmChefController {

	private final KmChefService service;
	
	@PreAuthorize("isAuthenticated()")        // 로그인한 사람만 접근할 수 있음
	@GetMapping("chef")   
    public String chef() {

		return "km/chef";
    }
	
	@PreAuthorize("isAuthenticated()")        // 로그인한 사람만 접근할 수 있음
	@GetMapping("recipeCount")
	@ResponseBody
    public Map<String,Integer> recipeCount(@AuthenticationPrincipal CustomUserDetails_kth userDetails) {
    	
		long userseq = userDetails.getUserseq();
		
		Map<String,Integer> paraMap = new HashMap<>();
		
		int n = service.recipeCount(userseq);
				
		paraMap.put("n", n);
    	
		return paraMap;
    }
	
	@PreAuthorize("isAuthenticated()")        // 로그인한 사람만 접근할 수 있음
	@PostMapping("chefApply")
	@ResponseBody
    public Map<String,Integer> chefApply(@AuthenticationPrincipal CustomUserDetails_kth userDetails) {
    	
		long userseq = userDetails.getUserseq();
		
		Map<String,Integer> paraMap = new HashMap<>();
		
		int n = service.chefApply(userseq);
				
		paraMap.put("n", n);
    	
		return paraMap;
    }	
	
	@PreAuthorize("isAuthenticated()")        // 로그인한 사람만 접근할 수 있음
	@GetMapping("applyReveal")
	@ResponseBody
    public Map<String,String> applyReveal(@AuthenticationPrincipal CustomUserDetails_kth userDetails) {
    	
		long userseq = userDetails.getUserseq();
		
		Map<String,String> paraMap = new HashMap<>();
		
		String approval_status = service.applyReveal(userseq);
				
		paraMap.put("approval_status", approval_status);
    	
		return paraMap;
    }
	
    	
}
