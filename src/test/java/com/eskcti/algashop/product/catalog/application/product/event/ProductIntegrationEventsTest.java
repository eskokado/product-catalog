package com.eskcti.algashop.product.catalog.application.product.event;

import com.eskcti.algashop.product.catalog.application.IntegrationEvent;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProductIntegrationEventsTest {

    @Test
    void productAddedShouldExposeFieldsThroughBuilder() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime addedAt = OffsetDateTime.now();

        ProductAddedIntegrationEvent event = ProductAddedIntegrationEvent.builder()
                .productId(productId)
                .addedAt(addedAt)
                .build();

        assertThat(event.getProductId()).isEqualTo(productId);
        assertThat(event.getAddedAt()).isEqualTo(addedAt);
        assertThat(event.getAggregateId()).isEqualTo(productId.toString());
    }

    @Test
    void productAddedShouldExposeFieldsThroughSetters() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime addedAt = OffsetDateTime.now();

        ProductAddedIntegrationEvent event = new ProductAddedIntegrationEvent();
        event.setProductId(productId);
        event.setAddedAt(addedAt);

        assertThat(event.getProductId()).isEqualTo(productId);
        assertThat(event.getAddedAt()).isEqualTo(addedAt);
        assertThat(event).hasToString(event.toString());
        assertThat(event).isEqualTo(new ProductAddedIntegrationEvent(productId, addedAt));
        assertThat(event).hasSameHashCodeAs(new ProductAddedIntegrationEvent(productId, addedAt));
        assertThat(event).isNotEqualTo(null);
        assertThat(event).isNotEqualTo("another-type");
    }

    @Test
    void productAddedShouldReturnNullAggregateIdWhenProductIdIsMissing() {
        ProductAddedIntegrationEvent event = ProductAddedIntegrationEvent.builder().build();

        assertThat(event.getAggregateId()).isNull();
    }

    @Test
    void productDelistedShouldExposeFieldsThroughBuilder() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime delistedAt = OffsetDateTime.now();

        ProductDelistedIntegrationEvent event = ProductDelistedIntegrationEvent.builder()
                .productId(productId)
                .delistedAt(delistedAt)
                .build();

        assertThat(event.getProductId()).isEqualTo(productId);
        assertThat(event.getDelistedAt()).isEqualTo(delistedAt);
        assertThat(event.getAggregateId()).isEqualTo(productId.toString());
        assertThat(event).hasToString(event.toString());
    }

    @Test
    void productDelistedShouldExposeFieldsThroughSetters() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime delistedAt = OffsetDateTime.now();

        ProductDelistedIntegrationEvent event = new ProductDelistedIntegrationEvent();
        event.setProductId(productId);
        event.setDelistedAt(delistedAt);

        assertThat(event.getProductId()).isEqualTo(productId);
        assertThat(event.getDelistedAt()).isEqualTo(delistedAt);
        assertThat(event).hasToString(event.toString());
    }

    @Test
    void productDelistedShouldReturnNullAggregateIdWhenProductIdIsMissing() {
        ProductDelistedIntegrationEvent event = ProductDelistedIntegrationEvent.builder().build();

        assertThat(event.getAggregateId()).isNull();
    }

    @Test
    void productListedShouldExposeFieldsThroughBuilder() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime listedAt = OffsetDateTime.now();

        ProductListedIntegrationEvent event = ProductListedIntegrationEvent.builder()
                .productId(productId)
                .listedAt(listedAt)
                .build();

        assertThat(event.getProductId()).isEqualTo(productId);
        assertThat(event.getListedAt()).isEqualTo(listedAt);
        assertThat(event.getAggregateId()).isEqualTo(productId.toString());
        assertThat(event).hasToString(event.toString());
    }

    @Test
    void productListedShouldExposeFieldsThroughSetters() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime listedAt = OffsetDateTime.now();

        ProductListedIntegrationEvent event = new ProductListedIntegrationEvent();
        event.setProductId(productId);
        event.setListedAt(listedAt);

        assertThat(event.getProductId()).isEqualTo(productId);
        assertThat(event.getListedAt()).isEqualTo(listedAt);
        assertThat(event).hasToString(event.toString());
    }

    @Test
    void productListedShouldReturnNullAggregateIdWhenProductIdIsMissing() {
        ProductListedIntegrationEvent event = ProductListedIntegrationEvent.builder().build();

        assertThat(event.getAggregateId()).isNull();
    }

    @Test
    void integrationEventsShouldExtendIntegrationEventContract() {
        assertThat(ProductAddedIntegrationEvent.builder().build()).isInstanceOf(IntegrationEvent.class);
        assertThat(ProductDelistedIntegrationEvent.builder().build()).isInstanceOf(IntegrationEvent.class);
        assertThat(ProductListedIntegrationEvent.builder().build()).isInstanceOf(IntegrationEvent.class);
    }
}
