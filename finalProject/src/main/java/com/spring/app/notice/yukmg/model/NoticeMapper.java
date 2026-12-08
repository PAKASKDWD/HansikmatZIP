package com.spring.app.notice.yukmg.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.notice.yukmg.domain.NoticeDTO;

@Mapper
public interface NoticeMapper {
	// 1. 팔로우 알림 목록 조회 (신규/읽음 전체 조회 후 화면 또는 서비스에서 분리)
    List<NoticeDTO> selectFollowNoticeList(int loginUserseq);

    // 2. 알림 읽음 처리 (view_status: 0 -> 1)
    int updateNoticeRead(int noticeseq);

    // 3. (참고) 누군가 나를 팔로우했을 때 tbl_notice에 알림 1건 등록
    int insertFollowNotice(NoticeDTO noticeDTO);
}
