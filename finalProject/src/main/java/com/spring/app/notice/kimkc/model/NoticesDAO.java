package com.spring.app.notice.kimkc.model;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NoticesDAO {

	// 팔로우 알림 보내기
	void insertFollowNotice(@Param("followerUserseq") long followerUserseq, @Param("followingUserseq") int followingUserseq, @Param("followerNick") String followerNick);

	// 언팔로우 시 팔로우 알림 삭제하기(미열람만)
	void deleteFollowNotice(@Param("followerUserseq") long followerUserseq, @Param("followingUserseq") int followingUserseq);

	// 댓글, 대댓글 알림 보내기
	void insertCommentToRcpNotice(Map<String, String> paraMap);

	// 미열람 댓글 알림 삭제하기
	void deleteCommentToRcpNotice(Map<String, Object> noticeMap);

}
