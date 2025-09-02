package com.parinaama.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Core Platform Service Application
 * Handles business template management and core platform operations
 */
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.parinaama.platform",
    "com.parinaama.common"
})
@EntityScan(basePackages = "com.parinaama.entities")
@EnableJpaRepositories(basePackages = "com.parinaama.platform.repository")
public class CorePlatformServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CorePlatformServiceApplication.class, args);
    }
}