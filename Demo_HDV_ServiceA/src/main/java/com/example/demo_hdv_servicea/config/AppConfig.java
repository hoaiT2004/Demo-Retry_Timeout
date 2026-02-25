package com.example.demo_hdv_servicea.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;
@Configuration
public class AppConfig {
    // Client cho Case 1: Không giới hạn thời gian chờ (hoặc mặc định system)
    @Bean
    public RestTemplate noTimeoutRestTemplate(RestTemplateBuilder builder) {
        return builder.setReadTimeout(Duration.ofMinutes(5)).build();
    }
    // Client cho Case 2 & 3: Timeout sau 2 giây
    @Bean
    public RestTemplate timeoutRestTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(2))
                .build();
    }
}
