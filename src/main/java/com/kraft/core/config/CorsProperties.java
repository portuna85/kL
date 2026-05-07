package com.kraft.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "kraft.cors")
public record CorsProperties(List<String> origins) {
}
