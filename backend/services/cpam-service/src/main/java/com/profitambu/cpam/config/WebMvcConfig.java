package com.profitambu.cpam.config;

import com.profitambu.cpam.security.PlanAuthorizationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final PlanAuthorizationInterceptor planAuthorizationInterceptor;

    public WebMvcConfig(PlanAuthorizationInterceptor planAuthorizationInterceptor) {
        this.planAuthorizationInterceptor = planAuthorizationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(planAuthorizationInterceptor);
    }
}