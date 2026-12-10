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

    // 팔로우 알림 생성 (팔로우 서비스에서 호출)
    @Override
    public int createFollowNotice(int targetUserseq, int followerUserseq) {
        NoticeDTO dto = new NoticeDTO();
        dto.setFk_userseq(targetUserseq);         // 알림 수신자 (팔로우 당한 사람)
        dto.setFk_followerseq(followerUserseq);   // 팔로우 신청자
        dto.setNotice_contents("자세히 버튼을 눌러 나를 팔로우 하는 유저를 확인하세요.");
        return noticeMapper.insertFollowNotice(dto);
    }

    @Override
    public List<NoticeDTO> getFollowNoticeList(int loginUserseq) {
        return noticeMapper.selectFollowNoticeList(loginUserseq);
    }

    @Override
    public int markNoticeAsRead(int noticeseq) {
        return noticeMapper.updateNoticeRead(noticeseq);
    }
    
    @Override
    public int getUnreadNoticeCount(int loginUserseq) {
        return noticeMapper.selectUnreadNoticeCount(loginUserseq);
    }
    
    @Override
    public int removeNotice(int noticeseq, int loginUserseq) {
        NoticeDTO dto = new NoticeDTO();
        dto.setNoticeseq(noticeseq);
        dto.setFk_userseq(loginUserseq);
        return noticeMapper.deleteNotice(dto);
    }
}
