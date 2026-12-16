package com.spring.app.index.kth.interceptor;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;
import lombok.RequiredArgsConstructor;
import com.spring.app.rank.kth.service.RankService_kth;

@Component
@RequiredArgsConstructor
public class RecipeRankInterceptor_kth implements HandlerInterceptor {

    private final RankService_kth rankService;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        // 정상적인 레시피 상세 화면 요청만 집계
        if (!"GET".equals(request.getMethod()) || response.getStatus() != 200
                || modelAndView == null
                || !"recipe/kimkc/recipe_detail".equals(modelAndView.getViewName())) return;

        Object variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (!(variables instanceof Map<?, ?> pathVariables)) return;
        Object value = pathVariables.get("recipeseq");
        if (!(value instanceof String recipeseq) || !recipeseq.matches("[0-9]+")) return;

        long recipeId;
        try {
            recipeId = Long.parseLong(recipeseq);
        } catch (NumberFormatException e) {
            return;
        }
        if (recipeId <= 0) return;

        // 일별 조회수 집계 (서비스 및 DAO에 구현 필요)
        rankService.increaseRecipeRank(recipeId);
    }
}
