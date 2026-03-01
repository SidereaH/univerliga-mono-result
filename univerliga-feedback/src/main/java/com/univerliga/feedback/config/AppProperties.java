package com.univerliga.feedback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String mode, String version) {

    public boolean isDev() {
        return "dev".equalsIgnoreCase(mode);
    }
}
