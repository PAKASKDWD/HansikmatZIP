package com.spring.app.chatbot.kth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.spring.app.chatbot.kth.service.ChatBotService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class ChatBotRestController {
	
	private final ChatBotService chatBotService;
	
    @GetMapping("/api/question")
	public Flux<String> handleChat(@RequestParam("question") String question) throws Exception {
    	return chatBotService.generateAnswer(question);
	}
}
