package com.shopstream.store;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.shopstream.store.infrastructure.config.SearchProperties;

@SpringBootApplication
@EnableConfigurationProperties(SearchProperties.class)
public class ShopStreamApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopStreamApplication.class, args);
    }
}
