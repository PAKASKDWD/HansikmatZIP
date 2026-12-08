package com.spring.app.notice.yukmg.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.notice.yukmg.domain.NoticeDTO;
import com.spring.app.notice.yukmg.service.NoticeService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/notice")
public class NoticeController {
	
	private final NoticeService noticeService;
	
	@GetMapping(value="/notice_list")
	public String noticeList() {
		
		return "yukmg/notice_list";
	}
	
	// 1. 알림 페이지 초기 로딩 (신규/읽음 분리 전달)
    @GetMapping("/list")
    public String noticeList(Model model /*, @AuthenticationPrincipal CustomUserDetails user */) {
        // TODO: Spring Security 로그인 유저의 userseq 꺼내오기
        int loginUserseq = 1; // 테스트용 임시값

        List<NoticeDTO> allList = noticeService.getFollowNoticeList(loginUserseq);

        // view_status == 0 (신규), view_status == 1 (읽음) 분리
        List<NoticeDTO> unreadList = allList.stream()
                .filter(n -> n.getView_status() == 0)
                .collect(Collectors.toList());

        List<NoticeDTO> readList = allList.stream()
                .filter(n -> n.getView_status() == 1)
                .collect(Collectors.toList());

        model.addAttribute("unreadList", unreadList);
        model.addAttribute("readList", readList);

        return "notice/yukmg/notice"; // 실제 Thymeleaf 경로에 맞게 수정
    }

    // 2. '확인' 버튼 클릭 시 읽음 처리 (Ajax)
    @PostMapping("/read")
    @ResponseBody
    public Map<String, Object> readNotice(@RequestParam("noticeseq") int noticeseq) {
        int result = noticeService.markNoticeAsRead(noticeseq);

        Map<String, Object> map = new HashMap<>();
        map.put("success", result > 0);
        return map;
    }

    // 3. (선택) Ajax로 신규 알림 목록 JSON 조회 시 사용
    @GetMapping("/api/list")
    @ResponseBody
    public List<NoticeDTO> getNoticeListJson(/* @AuthenticationPrincipal ... */) {
        int loginUserseq = 1; // 테스트용 임시값
        return noticeService.getFollowNoticeList(loginUserseq);
    }
}
