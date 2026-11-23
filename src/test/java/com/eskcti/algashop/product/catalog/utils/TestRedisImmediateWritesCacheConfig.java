package com.eskcti.algashop.product.catalog.utils;

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * Torna as escritas de cache sincronas nos testes.
 *
 * <p>Desde o Spring Data Redis 4.0 o {@code RedisCacheWriter} usa escrita assincrona por padrao,
 * o que impede verificar {@code put}/{@code evict}/{@code clear} imediatamente apos a operacao.</p>
 */
@TestConfiguration
public class TestRedisImmediateWritesCacheConfig {

    @Bean
    public RedisCacheManagerBuilderCustomizer immediateWritesCacheManagerCustomizer(
            RedisConnectionFactory redisConnectionFactory) {
        return builder -> builder.cacheWriter(RedisCacheWriter.create(redisConnectionFactory,
                configurer -> configurer.immediateWrites()));
    }

}
