package com.example.sse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableScheduling
public class SseConfig implements WebMvcConfigurer {

    /**
     * 配置异步请求的超时时间和线程池
     * 对于SSE长连接，需要较长的超时时间
     */
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        // 设置异步请求超时时间为1小时
        configurer.setDefaultTimeout(60 * 60 * 1000L);
    }
}
