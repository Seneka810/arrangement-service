package com.kordyk.arrangementservice;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode =
        EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableConfigurationProperties(AppPropertiesConfig.class)
@EnableJpaAuditing
@EnableScheduling
@EnableCaching
public class ArrangementServiceApplication {

  public static void main(final String[] args) {
    SpringApplication.run(ArrangementServiceApplication.class, args);
  }

}

