package org.minisurveymonkey;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SurveyorLoginInterceptor())
                .addPathPatterns(
                        "/surveyor",
                        "/surveys",
                        "/surveys/*",
                        "/surveys/*/close",
                        "/surveys/*/questions/**",
                        "/surveys/*/results");
    }
}
