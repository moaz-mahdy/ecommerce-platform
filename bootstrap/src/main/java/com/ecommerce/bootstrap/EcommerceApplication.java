package com.ecommerce.bootstrap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@Slf4j
@SpringBootApplication
@EnableAsync
@ComponentScan(basePackages = {
        "com.ecommerce.shared",
        "com.ecommerce.bootstrap",
        "com.ecommerce.modules.product",
        "com.ecommerce.modules.user",
        "com.ecommerce.modules.order"
})
@EntityScan(basePackages = {
        "com.ecommerce.modules.user.infrastructure.persistence",
        "com.ecommerce.modules.product.infrastructure.persistence",
        "com.ecommerce.modules.order.infrastructure.persistence.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.ecommerce.modules.user.infrastructure.persistence",
        "com.ecommerce.modules.product.infrastructure.persistence",
        "com.ecommerce.modules.order.infrastructure.persistence"
})
public class EcommerceApplication {

    public static void main(String[] args) {
        log.info("Starting E-Commerce Platform...");

        SpringApplication.run(EcommerceApplication.class, args);

        log.info("E-Commerce Platform started successfully!");
        log.info("API Documentation: http://localhost:8080/ecommerce/swagger-ui.html");
        log.info("Health Check: http://localhost:8080/ecommerce/api/health");
    }
}
