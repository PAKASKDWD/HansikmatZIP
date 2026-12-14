package com.spring.app.notice.yukmg.service;

import java.util.List;

import com.spring.app.notice.yukmg.domain.NoticeDTO;

public interface NoticeService {
	public int createFollowNotice(int targetUserseq, int followerUserseq);
	public List<NoticeDTO> getFollowNoticeList(int loginUserseq);
	public int markNoticeAsRead(int noticeseq);
	public int getUnreadNoticeCount(int loginUserseq);
	public int removeNotice(int noticeseq, int loginUserseq);
	public int createNewRecipeFollowerNotice(int writerUserseq, int recipeseq, String recipeTitle);
}
