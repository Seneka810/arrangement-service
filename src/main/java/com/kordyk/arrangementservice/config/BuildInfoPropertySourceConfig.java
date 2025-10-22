package com.kordyk.arrangementservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = "classpath:META-INF/build-info.properties",
        ignoreResourceNotFound = true)
public class BuildInfoPropertySourceConfig {
}
