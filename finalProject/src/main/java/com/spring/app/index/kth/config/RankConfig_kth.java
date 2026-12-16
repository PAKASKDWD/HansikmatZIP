package com.spring.app.index.kth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.spring.app.index.kth.interceptor.RecipeRankInterceptor_kth;
import com.spring.app.index.kth.interceptor.SearchRankInterceptor_kth;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class RankConfig_kth implements WebMvcConfigurer {

    private final RecipeRankInterceptor_kth recipeRankInterceptor;
    private final SearchRankInterceptor_kth searchRankInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(recipeRankInterceptor)
                .addPathPatterns("/kimkc/recipe/detail/**");

        registry.addInterceptor(searchRankInterceptor)
                .addPathPatterns("/search/list");
    }
}
