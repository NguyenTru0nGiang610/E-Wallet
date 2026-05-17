package com.example.ewallet.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
    basePackages = {"com.example.ewallet.account", "com.example.ewallet.transaction"}
)
public class DataStoreConfig {}
