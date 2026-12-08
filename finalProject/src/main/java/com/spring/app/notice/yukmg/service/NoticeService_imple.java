package com.spring.app.notice.yukmg.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.spring.app.notice.yukmg.domain.NoticeDTO;
import com.spring.app.notice.yukmg.model.NoticeMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoticeService_imple implements NoticeService {

	private final NoticeMapper noticeMapper;
	
	@Override
	public List<NoticeDTO> getFollowNoticeList(int loginUserseq) {
		return noticeMapper.selectFollowNoticeList(loginUserseq);
	}

	@Override
	public int markNoticeAsRead(int noticeseq) {
		return noticeMapper.updateNoticeRead(noticeseq);
	}

	@Override
	public int createFollowNotice(int targetUserseq, int followerUserseq) {
		NoticeDTO dto = new NoticeDTO();
        dto.setFk_userseq(targetUserseq);
        dto.setFk_followerseq(followerUserseq);
        dto.setNotice_contents("자세히 버튼을 눌러 나를 팔로우 하는 유저를 확인하세요.");
        return noticeMapper.insertFollowNotice(dto);
	}

}
