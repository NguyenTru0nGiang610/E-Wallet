package com.example.ewallet.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.example.ewallet.audit")
@ConditionalOnProperty(
    prefix = "ewallet.mongo.repositories",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true
)
public class MongoRepositoryConfig {}
