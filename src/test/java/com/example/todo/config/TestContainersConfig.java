package com.example.todo.config;

import org.junit.jupiter.api.AfterAll;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration
public abstract class TestContainersConfig {

    static PostgreSQLContainer<?> postgres;

    static MongoDBContainer mongodb;

    static GenericContainer<?> redis;

    static {
        // This block runs ONCE when class is loaded
        postgres = new PostgreSQLContainer<>("postgres:15-alpine");
        mongodb = new MongoDBContainer("mongo:7");
        redis = new GenericContainer<>("redis:7-alpine")
                .withExposedPorts(6379);

        postgres.start();
        mongodb.start();
        redis.start();
        System.out.println("✅ All containers started successfully!");
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // PostgreSQL
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        // MongoDB
        registry.add("spring.data.mongodb.uri", mongodb::getReplicaSetUrl);

        // Redis
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @AfterAll
    static void tearDown() {
        postgres.stop();
        mongodb.stop();
        redis.stop();
    }


}
