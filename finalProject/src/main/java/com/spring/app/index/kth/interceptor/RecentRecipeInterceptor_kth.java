package com.spring.app.index.kth.interceptor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;

public class RecentRecipeInterceptor_kth implements HandlerInterceptor {

    // 로그인 여부에 따라 쿠키 이름 구분
    public static String getCookieName() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal()
                    instanceof CustomUserDetails_kth principal) {

            return "recentRecipe_" + principal.getUserseq();
        }

        return "recentRecipe_guest";
    }

    // 최근 본 레시피 쿠키 조회
    public static List<String> getRecentRecipes(HttpServletRequest request) {

        List<String> list = new ArrayList<>();
        Cookie[] cookies = request.getCookies();

        if (cookies == null) return list;

        String cookieName = getCookieName();

        for (Cookie cookie : cookies) {

            if (cookieName.equals(cookie.getName())) {

                for (String id : cookie.getValue().split("-")) {

                    if (id.matches("[0-9]{1,18}") && !list.contains(id)) {
                        list.add(id);
                    }

                    if (list.size() >= 8) break;
                }

                break;
            }
        }

        return list;
    }

    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) {

        if (!"GET".equals(request.getMethod())
                || response.getStatus() != 200
                || modelAndView == null
                || !"recipe/kimkc/recipe_detail"
                    .equals(modelAndView.getViewName())) return;

        Object variables = request.getAttribute(
                HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        if (!(variables instanceof Map<?, ?> pathVariables)) return;

        Object value = pathVariables.get("recipeseq");

        if (!(value instanceof String recipeseq)
                || !recipeseq.matches("[0-9]{1,18}")) return;

        // 기존 최근 본 레시피 조회
        List<String> recentRecipeList = getRecentRecipes(request);

        // 중복 제거 후 가장 앞에 추가
        recentRecipeList.remove(recipeseq);
        recentRecipeList.add(0, recipeseq);

        // 최대 8개 유지
        while (recentRecipeList.size() > 8) {
            recentRecipeList.remove(recentRecipeList.size() - 1);
        }

        // 쿠키 저장
        Cookie cookie = new Cookie(
                getCookieName(),
                String.join("-", recentRecipeList));

        cookie.setMaxAge(60 * 60 * 24);
        cookie.setPath(request.getContextPath().isEmpty()
                ? "/" : request.getContextPath());
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());

        response.addCookie(cookie);
    }
}