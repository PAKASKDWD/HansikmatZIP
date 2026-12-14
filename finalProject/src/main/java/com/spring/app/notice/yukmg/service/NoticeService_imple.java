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
    
    @Override
    public int createNewRecipeFollowerNotice(int writerUserseq, int recipeseq, String recipeTitle) {
        NoticeDTO dto = new NoticeDTO();
        dto.setFk_userseq(writerUserseq);     // 쿼리에서 following_userseq 조건으로 사용할 레시피 작성자 번호
        dto.setFk_recipeseq(recipeseq);       // 클릭 시 이동할 레시피 번호
        dto.setNotice_contents(recipeTitle);  // 쿼리에서 알림 문구 조합에 사용할 레시피 제목
        return noticeMapper.insertNewRecipeFollowerNotice(dto);
    }
}
