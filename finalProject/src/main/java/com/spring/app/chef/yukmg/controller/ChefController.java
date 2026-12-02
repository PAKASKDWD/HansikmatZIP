package com.spring.app.chef.yukmg.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.app.chef.yukmg.domain.ChefDTO;
import com.spring.app.chef.yukmg.service.ChefService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/")
public class ChefController {

	private final ChefService chefservice;
	
	// 누구나 접근 가능한 URL
    // 조건이 없으므로, 로그인을 하지 않은 상태이거나 또는 로그인을 성공한 상태 모두 메뉴가 보여지는 것이다 
    @GetMapping(value="everybody")
    public String everybody(){
       
       return "security/yukmg/everybody";
    }
	    
    // 누구나 접근 가능한 URL. 쉐프 - 랭킹
    @GetMapping(value="chef/chef_list")
    public String chefRanking(@RequestParam(name="tab", defaultValue="ranking") String tab,
                              @RequestParam(name="sortType", defaultValue="follower") String sortType,
                              @RequestParam(name="chefNicknameSearch", defaultValue="") String chefNicknameSearch,
                              @RequestParam(name="currentShowPageNo", defaultValue="1") int currentShowPageNo,
                              Authentication authentication, // ★ 로그인 정보 추가
                              Model model) {
        
        chefNicknameSearch = chefNicknameSearch.trim(); // 앞뒤 공백 제거
        
        Map<String, String> paraMap = new HashMap<>();
        paraMap.put("tab", tab);
        paraMap.put("sortType", sortType);
        paraMap.put("chefNicknameSearch", chefNicknameSearch);
        
     // ★ 로그인 상태라면 로그인한 회원의 userseq를 paraMap에 추가 (비로그인 시 "0")
        Long loginUserseq = 0L;
        if (authentication != null && authentication.isAuthenticated() 
            && !(authentication instanceof AnonymousAuthenticationToken)) {
            Long seq = chefservice.getUserseqByUserid(authentication.getName());
            if (seq != null) {
                loginUserseq = seq;
            }
        }
        paraMap.put("loginUserseq", String.valueOf(loginUserseq));
        
        int sizePerPage = 20;
        // ★ 검색어가 있을 경우 검색된 셰프 수만 카운트하도록 paraMap 전달
        int totalCount = chefservice.getTotalChefCount(paraMap); 
        int totalPage = (int) Math.ceil((double) totalCount / sizePerPage);
        
        if (currentShowPageNo < 1) {
            currentShowPageNo = 1;
        } else if (totalPage > 0 && currentShowPageNo > totalPage) {
            currentShowPageNo = totalPage;
        }
        
        int startRno = ((currentShowPageNo - 1) * sizePerPage) + 1;
        int endRno = startRno + sizePerPage - 1;
        
        paraMap.put("startRno", String.valueOf(startRno));
        paraMap.put("endRno", String.valueOf(endRno));
        
        List<ChefDTO> chefDTOList = chefservice.getChefRanking(paraMap);
        
        int blockSize = 5;
        int startPage = ((currentShowPageNo - 1) / blockSize) * blockSize + 1;
        int endPage = startPage + blockSize - 1;
        if (endPage > totalPage) {
            endPage = totalPage;
        }
        
        model.addAttribute("chefDTOList", chefDTOList);
        model.addAttribute("loginUserseq", loginUserseq); // ★ 본인 카드 팔로우 버튼 숨김 처리용
        model.addAttribute("tab", tab);
        model.addAttribute("sortType", sortType);
        model.addAttribute("chefNicknameSearch", chefNicknameSearch); // ★ 뷰로 다시 전달
        model.addAttribute("currentShowPageNo", currentShowPageNo);
        model.addAttribute("sizePerPage", sizePerPage);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("mainTab", "chef");
        
        return "chef/yukmg/chef_list";
    }
    
    // ★ 팔로우 / 언팔로우 토글 (Ajax 요청 처리)
    @PostMapping(value="chef/toggleFollow")
    @ResponseBody
    public Map<String, Object> toggleFollow(@RequestParam("followingUserseq") Long followingUserseq,
                                            Authentication authentication) {
        Map<String, Object> resultMap = new HashMap<>();
        
        // 1. 비로그인 체크
        if (authentication == null || !authentication.isAuthenticated()
    		|| (authentication instanceof AnonymousAuthenticationToken)) {
            resultMap.put("status", "NOT_LOGIN");
            return resultMap;
        }
        
        // 2. 로그인한 회원번호 조회
        Long loginUserseq = chefservice.getUserseqByUserid(authentication.getName());        
        if (loginUserseq == null) {
            resultMap.put("status", "NOT_LOGIN");
            return resultMap;
        }
        
        // 3. 자기 자신 팔로우 방지
        if (loginUserseq.equals(followingUserseq)) {
            resultMap.put("status", "SELF_FOLLOW");
            return resultMap;
        }
        
        // 4. 팔로우 토글 실행 및 갱신된 팔로워 수 반환
        boolean isFollowed = chefservice.toggleFollow(loginUserseq, followingUserseq);
        int followerCount = chefservice.getFollowerCount(followingUserseq);
        
        resultMap.put("status", "SUCCESS");
        resultMap.put("isFollowed", isFollowed);
        resultMap.put("followerCount", followerCount);
        
        return resultMap;
    }
    
    
    // 로그인 후 '팔로잉 쉐프' 탭
 	@PreAuthorize("isAuthenticated()")
 	@GetMapping(value="chef/following_list")	
 	public String followingChefList(@RequestParam(name="chefNicknameSearch", defaultValue="") String chefNicknameSearch,
 									@RequestParam(name="currentShowPageNo", defaultValue="1") int currentShowPageNo,
 									Authentication authentication,
 									Model model) {	 
 		
 		chefNicknameSearch = chefNicknameSearch.trim();
 		
 		Long loginUserseq = 0L;
 		if (authentication != null && authentication.isAuthenticated() 
 			&& !(authentication instanceof AnonymousAuthenticationToken)) {
 			Long seq = chefservice.getUserseqByUserid(authentication.getName());
 			if (seq != null) {
 				loginUserseq = seq;
 			}
 		}
 		
 		Map<String, String> paraMap = new HashMap<>();
 		paraMap.put("loginUserseq", String.valueOf(loginUserseq));
 		paraMap.put("chefNicknameSearch", chefNicknameSearch);
 		
 		int sizePerPage = 20;
 		int totalCount = chefservice.getTotalFollowingChefCount(paraMap);
 		int totalPage = (int) Math.ceil((double) totalCount / sizePerPage);
 		
 		if (currentShowPageNo < 1) {
 			currentShowPageNo = 1;
 		} else if (totalPage > 0 && currentShowPageNo > totalPage) {
 			currentShowPageNo = totalPage;
 		}
 		
 		int startRno = ((currentShowPageNo - 1) * sizePerPage) + 1;
 		int endRno = startRno + sizePerPage - 1;
 		
 		paraMap.put("startRno", String.valueOf(startRno));
 		paraMap.put("endRno", String.valueOf(endRno));
 		
 		List<ChefDTO> chefDTOList = chefservice.getFollowingChefList(paraMap);
 		
 		int blockSize = 5;
 		int startPage = ((currentShowPageNo - 1) / blockSize) * blockSize + 1;
 		int endPage = startPage + blockSize - 1;
 		if (endPage > totalPage) {
 			endPage = totalPage;
 		}
 		
 		model.addAttribute("chefDTOList", chefDTOList);
 		model.addAttribute("loginUserseq", loginUserseq);
 		model.addAttribute("chefNicknameSearch", chefNicknameSearch);
 		model.addAttribute("currentShowPageNo", currentShowPageNo);
 		model.addAttribute("sizePerPage", sizePerPage);
 		model.addAttribute("totalPage", totalPage);
 		model.addAttribute("startPage", startPage);
 		model.addAttribute("endPage", endPage);
 		model.addAttribute("mainTab", "following");
 		
 		return "chef/yukmg/chef_list"; 
 	}
	
}
