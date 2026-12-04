package com.spring.app.academy.yukmg.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/")
public class AcademyController {

	// yml의 계층 구조(kakao -> map -> key)를 점(.)으로 연결해 가져옵니다.
    @Value("${kakao.map.key}")
    private String kakaoMapKey;
	
	@GetMapping(value="academy/nearbyAcademy")
	public String nearbyAcademy(Model model) {
		model.addAttribute("kakaoKey", kakaoMapKey);
		return "academy/yukmg/nearbyAcademy";
	}
	
}
