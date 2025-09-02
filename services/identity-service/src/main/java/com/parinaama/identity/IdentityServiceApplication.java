package com.parinaama.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Identity Service Application
 * Handles authentication, authorization, and user management
 */
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.parinaama.identity",
    "com.parinaama.common"
})
@EntityScan(basePackages = "com.parinaama.entities")
@EnableJpaRepositories(basePackages = "com.parinaama.identity.repository")
public class IdentityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdentityServiceApplication.class, args);
    }
}