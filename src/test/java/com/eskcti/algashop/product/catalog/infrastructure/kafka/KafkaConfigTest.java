package com.eskcti.algashop.product.catalog.infrastructure.kafka;

import com.eskcti.algashop.product.catalog.application.product.event.ProductAddedIntegrationEvent;
import com.eskcti.algashop.product.catalog.application.product.event.ProductIntegrationEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaConfigTest {

    private static final String TOPIC_NAME = "product-catalog.product.events";

    private final KafkaConfig config = new KafkaConfig();

    @Test
    @SuppressWarnings("unchecked")
    void shouldPublishIntegrationEventUsingAggregateIdAsKey() {
        KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
        AlgaShopMessagingKafkaProperties properties = new AlgaShopMessagingKafkaProperties();
        properties.setProductEventTopicName(TOPIC_NAME);

        ProductIntegrationEventPublisher publisher =
                config.productIntegrationEventPublisher(kafkaTemplate, properties);

        UUID productId = UUID.randomUUID();
        ProductAddedIntegrationEvent event = ProductAddedIntegrationEvent.builder()
                .productId(productId)
                .addedAt(OffsetDateTime.now())
                .build();

        publisher.send(event);

        verify(kafkaTemplate).send(TOPIC_NAME, productId.toString(), event);
    }

    @Test
    void shouldDefineProductsEventTopic() {
        NewTopic topic = config.productsEventTopic();

        assertThat(topic.name()).isEqualTo(TOPIC_NAME);
        assertThat(topic.numPartitions()).isEqualTo(3);
        assertThat(topic.replicationFactor()).isEqualTo((short) 3);
        assertThat(topic.configs()).containsEntry("min.insync.replicas", "2");
    }
}
