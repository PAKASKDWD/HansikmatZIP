package com.spring.app.notice.yukmg.domain;

import lombok.Data;

@Data
public class NoticeDTO {
	private int noticeseq;
    private int fk_userseq;
    private String notice_contents;
    private Integer fk_followerseq; // NULL 허용을 위해 래퍼 클래스(Integer) 사용
    private Integer fk_eventseq;
    private Integer fk_recipeseq;
    private int view_status;        // 0: 안읽음, 1: 읽음

    // JOIN 컬럼 매핑용 필드
    private String nickname;
    private String profile_sysfilename;
    private String notice_date;
    
    // 1. 어떤 FK가 들어있는지에 따라 클릭 시 이동할 경로 반환
    public String getTargetUrl() {
        if (fk_recipeseq != null) {
            return "/recipe/detail?recipeseq=" + fk_recipeseq;
        } else if (fk_eventseq != null) {
            return "/event/detail?eventseq=" + fk_eventseq;
        } else if (fk_followerseq != null) {
            return "/chef/profile?userseq=" + fk_followerseq;
        }
        return "#";
    }
    
    // 2. HTML 아이콘 분기용 알림 유형 반환 (${notice.noticeType})
    public String getNoticeType() {
        if (fk_followerseq != null) {
            return "FOLLOW";
        } else if (fk_recipeseq != null) {
            return "NEW_RECIPE"; // 추후 댓글/후기 컬럼 추가 시 세분화 가능
        } else if (fk_eventseq != null) {
            return "EVENT";
        }
        return "DEFAULT";
    }

    // 3. HTML 제목 출력용 문구 반환 (${notice.noticeTitle})
    public String getNoticeTitle() {
        if (fk_followerseq != null) {
            return (nickname != null ? nickname : "회원") + "님이 나를 팔로우합니다.";
        } else if (fk_recipeseq != null) {
            return (nickname != null ? nickname : "쉐프") + "님께서 신규 레시피를 등록했습니다!";
        } else if (fk_eventseq != null) {
            return "내가 참여한 이벤트 결과를 확인하세요.";
        }
        return "새로운 알림이 도착했습니다.";
    }
}
