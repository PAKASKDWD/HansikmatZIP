package com.spring.app.notice.yukmg.domain;

import lombok.Data;

@Data
public class NoticeDTO {
    // tbl_notice 기본 컬럼 매핑 필드
    private int noticeseq;
    private int fk_userseq;
    private String notice_contents; // 각 파트에서 INSERT한 실제 알림 본문
    private Integer fk_followerseq; // NULL 허용을 위해 래퍼 클래스(Integer) 사용
    private Integer fk_eventseq;
    private Integer fk_recipeseq;
    private int view_status;        // 0: 안읽음, 1: 읽음
    private String notice_date;     // tbl_notice.notice_date

    // JOIN 컬럼 매핑용 필드
    private String nickname;
    private String profile_sysfilename;
    
    // 1. 어떤 FK가 들어있는지에 따라 클릭 시 이동할 경로 반환 (${notice.targetUrl})
    public String getTargetUrl() {
        if (fk_recipeseq != null) {
            return "/kimkc/recipe/detail/" + fk_recipeseq;
        } else if (fk_eventseq != null) {
            return "/event/detail/" + fk_eventseq;
        } else if (fk_followerseq != null) {
            return "/myActivity?userseq=" + fk_followerseq;
        }
        return "#";
    }

    // 2. HTML 제목 출력용 문구 반환 (${notice.noticeTitle}) - 통일
    public String getNoticeTitle() {
        return "새로운 알림이 도착했습니다.";
    }
   
}