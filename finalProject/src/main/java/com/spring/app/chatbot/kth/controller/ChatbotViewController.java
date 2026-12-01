package com.spring.app.chatbot.kth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChatbotViewController {

	@GetMapping("/recipe/chatBot")
	public String chatForm() {
		return "recipe/kth/main";
	}
	
}
