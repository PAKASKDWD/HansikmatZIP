package com.spring.app.index.kth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.spring.app.index.kth.interceptor.RecentRecipeInterceptor_kth;

@Configuration
public class RecentRecipeConfig_kth implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RecentRecipeInterceptor_kth())
                .addPathPatterns("/kimkc/recipe/detail/**");
    }
}
