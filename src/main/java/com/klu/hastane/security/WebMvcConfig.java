package com.klu.hastane.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final KimlikDogrulamaInterceptor kimlikDogrulamaInterceptor;

    public WebMvcConfig(KimlikDogrulamaInterceptor kimlikDogrulamaInterceptor) {
        this.kimlikDogrulamaInterceptor = kimlikDogrulamaInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(kimlikDogrulamaInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/giris", "/api/auth/kayit");
    }
}
