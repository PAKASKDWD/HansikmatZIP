package com.spring.app.mypage.kth.service;

import java.util.Map;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
@EnableScheduling
public class MembershipScheduler_kth {
    private static final Logger log = LoggerFactory.getLogger(MembershipScheduler_kth.class);
    private final MypageService_kth service;

    public MembershipScheduler_kth(MypageService_kth service) {
        this.service = service;
    }

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Seoul")
    public void processMemberships() {
        service.expireMembership();
        for (Map<String, Object> row : service.getRenewalMemberships()) {
            long mbrseq = ((Number) row.get("mbrseq")).longValue();
            long userseq = ((Number) row.get("userseq")).longValue();
            try {
                service.processRenewal(userseq, mbrseq);
            } catch (Exception e) {
                log.warn("멤버십 정기결제 확인 필요: mbrseq={}, error={}", mbrseq, e.getClass().getSimpleName());
            }
        }
    }
}
