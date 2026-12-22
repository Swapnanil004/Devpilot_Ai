package com.devpilot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Kept off the main class so that web slice tests do not need JPA. */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
