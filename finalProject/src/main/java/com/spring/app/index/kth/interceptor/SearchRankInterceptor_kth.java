package com.spring.app.index.kth.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import lombok.RequiredArgsConstructor;
import com.spring.app.rank.kth.service.RankService_kth;

@Component
@RequiredArgsConstructor
public class SearchRankInterceptor_kth implements HandlerInterceptor {

    private final RankService_kth rankService;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        if (!"GET".equals(request.getMethod()) || response.getStatus() != 200
                || modelAndView == null || modelAndView.getViewName() == null
                || modelAndView.getViewName().startsWith("redirect:")) return;

        String keyword = request.getParameter("keyword");
        if (keyword == null || keyword.isBlank()) return;

        // 페이징 요청은 검색 횟수에서 제외 (실제 파라미터명 확인 필요)
        if (request.getParameter("currentShowPageNo") != null
                || request.getParameter("page") != null) return;

        // 일별 검색 횟수 집계 (서비스 및 DAO에 구현 필요)
        rankService.increaseSearchRank(keyword.trim());
    }
}
