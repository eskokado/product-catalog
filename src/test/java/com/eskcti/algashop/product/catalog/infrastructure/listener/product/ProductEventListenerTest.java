package com.eskcti.algashop.product.catalog.infrastructure.listener.product;

import com.eskcti.algashop.product.catalog.application.IntegrationEvent;
import com.eskcti.algashop.product.catalog.application.product.event.ProductAddedIntegrationEvent;
import com.eskcti.algashop.product.catalog.application.product.event.ProductDelistedIntegrationEvent;
import com.eskcti.algashop.product.catalog.application.product.event.ProductIntegrationEventPublisher;
import com.eskcti.algashop.product.catalog.application.product.event.ProductListedIntegrationEvent;
import com.eskcti.algashop.product.catalog.application.utility.Mapper;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductAddedEvent;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductDelistedEvent;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductListedEvent;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductPlacedOnSaleEvent;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductPriceChangedEvent;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductRestockedEvent;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductSoldOutEvent;
import com.eskcti.algashop.product.catalog.infrastructure.utility.mapper.ApplicationMappingPropery;
import com.eskcti.algashop.product.catalog.infrastructure.utility.mapper.ModelMapperConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ProductEventListenerTest {

    private static final String IMAGE_STORAGE_URL = "http://localhost:4566/algashop-product-image";

    private final ProductIntegrationEventPublisher integrationEventPublisher =
            mock(ProductIntegrationEventPublisher.class);

    private ProductEventListener listener;

    @BeforeEach
    void setUp() {
        ApplicationMappingPropery applicationMappingPropery = new ApplicationMappingPropery();
        applicationMappingPropery.setImageStorageUrl(IMAGE_STORAGE_URL);
        ModelMapperConfig modelMapperConfig = new ModelMapperConfig();
        ReflectionTestUtils.setField(modelMapperConfig, "applicationMappingPropery", applicationMappingPropery);
        Mapper mapper = modelMapperConfig.mapper();
        listener = new ProductEventListener(integrationEventPublisher, mapper);
    }

    @Test
    void shouldPublishProductAddedIntegrationEvent() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime addedAt = OffsetDateTime.now();
        ProductAddedEvent event = ProductAddedEvent.builder()
                .productId(productId)
                .addedAt(addedAt)
                .build();

        listener.handle(event);

        ArgumentCaptor<IntegrationEvent> captor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventPublisher).send(captor.capture());
        assertThat(captor.getValue())
                .isInstanceOfSatisfying(ProductAddedIntegrationEvent.class, integrationEvent -> {
                    assertThat(integrationEvent.getProductId()).isEqualTo(productId);
                    assertThat(integrationEvent.getAddedAt()).isEqualTo(addedAt);
                });
    }

    @Test
    void shouldPublishProductDelistedIntegrationEvent() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime delistedAt = OffsetDateTime.now();
        ProductDelistedEvent event = ProductDelistedEvent.builder()
                .productId(productId)
                .delistedAt(delistedAt)
                .build();

        listener.handle(event);

        ArgumentCaptor<IntegrationEvent> captor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventPublisher).send(captor.capture());
        assertThat(captor.getValue())
                .isInstanceOfSatisfying(ProductDelistedIntegrationEvent.class, integrationEvent -> {
                    assertThat(integrationEvent.getProductId()).isEqualTo(productId);
                    assertThat(integrationEvent.getDelistedAt()).isEqualTo(delistedAt);
                });
    }

    @Test
    void shouldPublishProductListedIntegrationEvent() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime listedAt = OffsetDateTime.now();
        ProductListedEvent event = ProductListedEvent.builder()
                .productId(productId)
                .listedAt(listedAt)
                .build();

        listener.handle(event);

        ArgumentCaptor<IntegrationEvent> captor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(integrationEventPublisher).send(captor.capture());
        assertThat(captor.getValue())
                .isInstanceOfSatisfying(ProductListedIntegrationEvent.class, integrationEvent -> {
                    assertThat(integrationEvent.getProductId()).isEqualTo(productId);
                    assertThat(integrationEvent.getListedAt()).isEqualTo(listedAt);
                });
    }

    @Test
    void shouldOnlyLogProductPriceChangedEvent() {
        ProductPriceChangedEvent event = ProductPriceChangedEvent.builder()
                .productId(UUID.randomUUID())
                .oldRegularPrice(new BigDecimal("1500.00"))
                .oldSalePrice(new BigDecimal("1000.00"))
                .newRegularPrice(new BigDecimal("1600.00"))
                .newSalePrice(new BigDecimal("1100.00"))
                .build();

        assertThatCode(() -> listener.handle(event)).doesNotThrowAnyException();
        verifyNoInteractions(integrationEventPublisher);
    }

    @Test
    void shouldOnlyLogProductPlacedOnSaleEvent() {
        ProductPlacedOnSaleEvent event = ProductPlacedOnSaleEvent.builder()
                .productId(UUID.randomUUID())
                .regularPrice(new BigDecimal("1500.00"))
                .salePrice(new BigDecimal("1000.00"))
                .build();

        assertThatCode(() -> listener.handle(event)).doesNotThrowAnyException();
        verifyNoInteractions(integrationEventPublisher);
    }

    @Test
    void shouldOnlyLogProductRestockedEvent() {
        ProductRestockedEvent event = ProductRestockedEvent.builder()
                .productId(UUID.randomUUID())
                .build();

        assertThatCode(() -> listener.handle(event)).doesNotThrowAnyException();
        verifyNoInteractions(integrationEventPublisher);
    }

    @Test
    void shouldOnlyLogProductSoldOutEvent() {
        ProductSoldOutEvent event = ProductSoldOutEvent.builder()
                .productId(UUID.randomUUID())
                .build();

        assertThatCode(() -> listener.handle(event)).doesNotThrowAnyException();
        verifyNoInteractions(integrationEventPublisher);
    }
}
