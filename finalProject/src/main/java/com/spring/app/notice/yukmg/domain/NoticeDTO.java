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
    
    // 어떤 FK가 들어있는지에 따라 클릭 시 이동할 경로 반환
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
}
