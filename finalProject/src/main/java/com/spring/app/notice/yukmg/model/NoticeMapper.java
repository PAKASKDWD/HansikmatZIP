package com.spring.app.notice.yukmg.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.notice.yukmg.domain.NoticeDTO;

@Mapper
public interface NoticeMapper {
	int insertFollowNotice(NoticeDTO noticeDTO);
    List<NoticeDTO> selectFollowNoticeList(int loginUserseq);
    int updateNoticeRead(int noticeseq);
    int selectUnreadNoticeCount(int loginUserseq);
    int deleteNotice(NoticeDTO noticeDTO);
    int insertNewRecipeFollowerNotice(NoticeDTO noticeDTO);
}
