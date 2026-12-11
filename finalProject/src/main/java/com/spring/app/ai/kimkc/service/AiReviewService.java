package com.spring.app.ai.kimkc.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.spring.app.recipe.kimkc.domain.RecipeReviewDTO;
import com.spring.app.recipe.kimkc.model.RecipesDAO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiReviewService {

	private final RecipesDAO recipesDao;
    private final ChatClient.Builder chatClientBuilder; // Spring AI 자동 주입

    @Async
    public void summarizeReviewsAsync(Long recipeseq, int totalCount, double positiveRate) {
        try {
            // 1. 최신 리뷰 최대 30개 조회
            List<RecipeReviewDTO> reviews = recipesDao.getRecentReviewsForAi(recipeseq);
            if (reviews.isEmpty()) return;

            // 2. 리뷰 목록 문자열 조합
            StringBuilder sb = new StringBuilder();
            for (RecipeReviewDTO r : reviews) {
                sb.append("- [").append(r.getReview_rating()).append("점] ")
                  .append(r.getReview_content()).append("\n");
            }

            // 3. Spring AI ChatClient 생성 및 호출
            ChatClient chatClient = chatClientBuilder.build();

            String summary = chatClient.prompt()
                    .system("""
                        당신은 요리 레시피 플랫폼의 리뷰 요약 전문가입니다.
                        사용자들의 리뷰를 분석하여 전체적인 맛 평가, 조리 난이도, 꿀팁이나 아쉬운 점을 종합해
                        반드시 공백 포함 250자 이내의 자연스러운 한국어 한 문단으로 요약하세요.
                        인사말, 제목, 마크다운 기호, 이모지 없이 요약 본문만 출력하세요.
                        """)
                    .user("다음 레시피 리뷰들을 요약해 주세요:\n\n" + sb)
                    .call()
                    .content(); // AI 응답 텍스트 바로 추출

            if (summary == null || summary.isBlank()) {
                return;
            }

            summary = summary.trim();

            // 4. DB 컬럼 크기(NVARCHAR2(500)) 초과 방지
            if (summary.length() > 480) {
                summary = summary.substring(0, 480) + "...";
            }

            //System.out.println("요약이 있나요? : " + summary);
            
            // 5. tbl_recipe 테이블 업데이트
            Map<String, Object> paraMap = new HashMap<>();
            paraMap.put("recipeseq", recipeseq);
            paraMap.put("summary", summary);
            paraMap.put("positiveRate", positiveRate);
            paraMap.put("totalCount", totalCount);
            recipesDao.updateAiReviewSummary(paraMap);
            log.info("AI 리뷰 요약 갱신 완료 - recipeSeq: {}, count: {}", recipeseq, totalCount);

        } catch (Exception e) {
            log.error("AI 리뷰 요약 생성 실패 - recipeSeq: {}", recipeseq, e);
        }
    }
}
