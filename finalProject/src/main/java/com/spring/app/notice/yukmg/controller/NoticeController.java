package com.spring.app.notice.yukmg.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/")
public class NoticeController {
	
	@GetMapping(value="notice/notice_list")
	public String noticeList() {
		
		return "notice/yukmg/notice_list";
	}
	
	
}
