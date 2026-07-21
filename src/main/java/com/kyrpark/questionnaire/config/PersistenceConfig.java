package com.kyrpark.questionnaire.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Enables auto-managed created_at/updated_at timestamps and typed config props. */
@Configuration
@EnableJpaAuditing
@EnableConfigurationProperties({JwtProperties.class, StorageProperties.class})
public class PersistenceConfig {
}
