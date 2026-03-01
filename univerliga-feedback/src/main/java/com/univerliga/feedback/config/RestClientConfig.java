package com.univerliga.feedback.config;

import org.springframework.boot.web.client.ClientHttpRequestFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    RestClient restClient(RestClient.Builder builder) {
        return builder
                .requestFactory(ClientHttpRequestFactoryBuilder.simple()
                        .withReadTimeout(Duration.ofSeconds(5))
                        .withConnectTimeout(Duration.ofSeconds(3))
                        .build())
                .build();
    }
}
