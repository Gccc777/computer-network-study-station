package com.learning.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 计算机网络与信息安全课程智能体平台主应用类
 */
@SpringBootApplication
@EnableAsync
public class NetworkSecurityPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(NetworkSecurityPlatformApplication.class, args);
    }
}
