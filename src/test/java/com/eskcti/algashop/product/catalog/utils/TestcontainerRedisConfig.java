package com.eskcti.algashop.product.catalog.utils;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Container Redis compartilhado por toda a JVM de teste.
 *
 * <p>O bean declara um destroy method que nao pare o container: com o
 * {@code TestcontainersLifecycleBeanPostProcessor} do Spring Boot chamando {@code close()} na
 * destruicao de qualquer contexto, o primeiro contexto destruido derrubaria o container e
 * invalidaria as portas ja entregues aos demais contextos.</p>
 */
@TestConfiguration
public class TestcontainerRedisConfig {

    private static final int REDIS_PORT = 6379;

    private static final SharedRedisContainer REDIS_CONTAINER =
            new SharedRedisContainer("redis:8.4");

    static {
        REDIS_CONTAINER.start();
    }

    @Bean(destroyMethod = "keepAlive")
    @ServiceConnection(name = "redis")
    public GenericContainer<?> redisContainer() {
        if (!REDIS_CONTAINER.isRunning()) {
            REDIS_CONTAINER.start();
        }
        return REDIS_CONTAINER;
    }

    public static final class SharedRedisContainer extends GenericContainer<SharedRedisContainer> {

        SharedRedisContainer(String dockerImageName) {
            super(DockerImageName.parse(dockerImageName));
            withExposedPorts(REDIS_PORT);
        }

        public void keepAlive() {
            // intencionalmente vazio: o container e compartilhado por todos os contextos
            // da JVM de teste e so deve ser encerrado junto com ela (Ryuk).
        }

    }

}
