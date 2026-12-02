package com.spring.app.security.yukmg.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.app.security.yukmg.domain.UserDTO;
import com.spring.app.security.yukmg.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/")
public class UserController {

	private final UserService userservice;
	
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
                              Model model) {
        
        chefNicknameSearch = chefNicknameSearch.trim(); // 앞뒤 공백 제거
        
        Map<String, String> paraMap = new HashMap<>();
        paraMap.put("tab", tab);
        paraMap.put("sortType", sortType);
        paraMap.put("chefNicknameSearch", chefNicknameSearch);
        
        int sizePerPage = 20;
        // ★ 검색어가 있을 경우 검색된 셰프 수만 카운트하도록 paraMap 전달
        int totalCount = userservice.getTotalChefCount(paraMap); 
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
        
        List<UserDTO> userDTOList = userservice.getChefRanking(paraMap);
        
        int blockSize = 5;
        int startPage = ((currentShowPageNo - 1) / blockSize) * blockSize + 1;
        int endPage = startPage + blockSize - 1;
        if (endPage > totalPage) {
            endPage = totalPage;
        }
        
        model.addAttribute("userDTOList", userDTOList);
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
    
    // 로그인 후 '팔로잉 쉐프' 탭으로 바로 돌아오기 위한 전용 매핑	
	@PreAuthorize("isAuthenticated()")
	@GetMapping(value="chef/following_list")	
	public String followingChefList(@RequestParam(name="chefNicknameSearch", defaultValue="") String chefNicknameSearch
									, Model model) {	 
		model.addAttribute("mainTab", "following");	 
		model.addAttribute("chefNicknameSearch", chefNicknameSearch);
		return "chef/yukmg/chef_list"; 
	}
	
}
