package com.spring.app.member.kth.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// 요청에 포함된 JWT 토큰을 검증하고 인증정보를 설정하는 필터
@RequiredArgsConstructor
public class JwtAuthenticationFilter_kth extends OncePerRequestFilter {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider_kth jwtTokenProvider;


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 요청 헤더에서 JWT 토큰 가져오기
        String token = resolveToken(request);

        // 기존 인증정보가 없고 JWT 토큰이 존재하며 유효한 경우
        if (SecurityContextHolder.getContext().getAuthentication() == null
                && token != null
                && jwtTokenProvider.validateToken(token)) {

            try {

                // JWT 토큰에서 인증정보 가져오기
                Authentication authentication =
                        jwtTokenProvider.getAuthentication(token);

                // Spring Security에 인증정보 저장하기
                SecurityContextHolder.getContext()
                                     .setAuthentication(authentication);

            } catch (JwtException | IllegalArgumentException e) {

                SecurityContextHolder.clearContext();

            }

        }

        // 다음 필터로 요청 전달하기
        filterChain.doFilter(request, response);
    }


    // 요청 헤더에서 JWT 토큰 추출하기
    private String resolveToken(HttpServletRequest request) {

        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);

        if (StringUtils.hasText(bearerToken)
                && bearerToken.startsWith(BEARER_PREFIX)) {

            return bearerToken.substring(BEARER_PREFIX.length()).trim();

        }

        return null;
    }

}