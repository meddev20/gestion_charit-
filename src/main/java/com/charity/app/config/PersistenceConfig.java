package com.charity.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoRepositories(basePackages = "com.charity.app.repository")
@EnableMongoAuditing
public class PersistenceConfig {
}
