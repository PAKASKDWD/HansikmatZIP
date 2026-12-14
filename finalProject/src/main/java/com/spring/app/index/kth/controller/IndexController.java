
package com.spring.app.index.kth.controller;

import java.util.ArrayList;
import jakarta.servlet.http.HttpSession;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.app.index.kth.service.IndexService_kth;

@Controller
@RequestMapping(value="/")
public class IndexController {

	@Autowired
	private IndexService_kth service;
	
	
    //=== 메인 페이지 요청 === 
	@GetMapping("/") 
	public String main() {
		return "redirect:/index";
		
	}

	
    @GetMapping("/index")
    public String main(Model model, HttpSession session)  {
    	
    	
    	// 최신 레시피
        model.addAttribute("latestRecipes", service.getLatestRecipes());

        // 베스트 레시피
        model.addAttribute("bestRecipes", service.getBestRecipes());

        // 오늘의 레시피
        model.addAttribute("todayRecipe", service.getTodayRecipe());

        // 이달의 셰프
        model.addAttribute("monthlyChefs", service.getMonthlyChefs());

        // 이벤트 배너
        model.addAttribute("activeEvents", service.getActiveEvents());

        // 최근 본 레시피
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) session.getAttribute("recentRecipeList");

        if (list == null) {
            list = new ArrayList<>();
        }

        model.addAttribute("recentRecipes", service.getRecentRecipes(list));
    	
    	return "fragment/kth/index";
    }
    
    
}
