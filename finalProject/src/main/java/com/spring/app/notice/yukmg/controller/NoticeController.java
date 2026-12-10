package com.spring.app.notice.yukmg.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.chef.yukmg.service.ChefService;
import com.spring.app.notice.yukmg.domain.NoticeDTO;
import com.spring.app.notice.yukmg.service.NoticeService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping(value = "/notice")
public class NoticeController {
	
	private final NoticeService noticeService;
	private final ChefService chefService;
	
	// 1. 알림 목록 화면 조회
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/notice_list")
    public String noticeList(Model model, Principal principal /*, @AuthenticationPrincipal CustomUserDetails user */) {
    	// 1. 로그인한 사용자의 userid 추출
        String userid = principal.getName();
        
        // 2. userid로 실제 DB의 userseq 조회 (int loginUserseq = 1; 대신 사용!)
        int loginUserseq = chefService.getUserseqByUserid(userid).intValue();

        List<NoticeDTO> allList = noticeService.getFollowNoticeList(loginUserseq);

        // view_status == 0 (신규), view_status == 1 (읽음) 분리
        List<NoticeDTO> unreadList = allList.stream()
                .filter(n -> n.getView_status() == 0)
                .toList();

        List<NoticeDTO> readList = allList.stream()
                .filter(n -> n.getView_status() == 1)
                .toList();

        model.addAttribute("unreadList", unreadList);
        model.addAttribute("readList", readList);

        return "notice/yukmg/notice_list";
    }

    // 2. '확인' 버튼 클릭 시 DB 읽음 처리 (Ajax)
    @PostMapping("/read")
    @ResponseBody
    public Map<String, Object> readNotice(@RequestParam("noticeseq") int noticeseq) {
        int n = noticeService.markNoticeAsRead(noticeseq);
        return Map.of("success", n > 0);
    }
    
    // 3. 안 읽은 알림 개수 조회 (헤더 점 표시용 Ajax)
    @GetMapping("/unread-count")
    @ResponseBody
    public Map<String, Object> getUnreadCount(java.security.Principal principal) {
        if (principal == null) {
            return Map.of("unreadCount", 0);
        }
        String userid = principal.getName();
        int loginUserseq = chefService.getUserseqByUserid(userid).intValue();
        int unreadCount = noticeService.getUnreadNoticeCount(loginUserseq);
        
        return Map.of("unreadCount", unreadCount);
    }
    
    // 4. 알림 삭제 처리 (Ajax)
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/delete")
    @ResponseBody
    public Map<String, Object> deleteNotice(@RequestParam("noticeseq") int noticeseq,
                                            java.security.Principal principal) {
        String userid = principal.getName();
        int loginUserseq = chefService.getUserseqByUserid(userid).intValue();
        
        int n = noticeService.removeNotice(noticeseq, loginUserseq);
        return Map.of("success", n > 0);
    }
}
