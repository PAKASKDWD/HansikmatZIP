package com.spring.app.notice.yukmg.service;

import java.util.List;

import com.spring.app.notice.yukmg.domain.NoticeDTO;

public interface NoticeService {
	List<NoticeDTO> getFollowNoticeList(int loginUserseq);
    int markNoticeAsRead(int noticeseq);
    int createFollowNotice(int targetUserseq, int followerUserseq);
}
