package com.learning.platform.config;

import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * AI服务配置类
 */
@Configuration
public class AIConfig {

    @Value("${ai.qwen.connect-timeout:30}")
    private int connectTimeout;

    @Value("${ai.qwen.read-timeout:120}")
    private int readTimeout;

    @Value("${ai.qwen.write-timeout:60}")
    private int writeTimeout;

    /**
     * 配置OkHttpClient用于AI API调用
     */
    @Bean
    public OkHttpClient aiHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(connectTimeout, TimeUnit.SECONDS)
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .writeTimeout(writeTimeout, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }
}
