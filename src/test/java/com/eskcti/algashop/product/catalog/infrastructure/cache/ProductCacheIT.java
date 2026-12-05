package com.eskcti.algashop.product.catalog.infrastructure.cache;

import com.eskcti.algashop.product.catalog.application.category.management.CategoryInput;
import com.eskcti.algashop.product.catalog.application.category.management.CategoryManagementService;
import com.eskcti.algashop.product.catalog.application.product.management.ProductInput;
import com.eskcti.algashop.product.catalog.application.product.management.ProductManagementApplicationService;
import com.eskcti.algashop.product.catalog.application.product.event.ProductIntegrationEventPublisher;
import com.eskcti.algashop.product.catalog.application.product.query.ProductDetailOutput;
import com.eskcti.algashop.product.catalog.application.product.query.ProductQueryService;
import com.eskcti.algashop.product.catalog.domain.model.product.ProductRepository;
import com.eskcti.algashop.product.catalog.utils.MockJwtDecoderConfig;
import com.eskcti.algashop.product.catalog.utils.TestRedisImmediateWritesCacheConfig;
import com.eskcti.algashop.product.catalog.utils.TestcontainerMongoDBConfig;
import com.eskcti.algashop.product.catalog.utils.TestcontainerRedisConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.cache.type=redis")
@Import({ TestcontainerMongoDBConfig.class, TestcontainerRedisConfig.class,
        TestRedisImmediateWritesCacheConfig.class, MockJwtDecoderConfig.class })
class ProductCacheIT {

    private static final String PRODUCTS_CACHE = "algashop:products:v1";

    @Autowired
    private ProductQueryService productQueryService;

    @Autowired
    private ProductManagementApplicationService productManagementApplicationService;

    @Autowired
    private CategoryManagementService categoryManagementService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoSpyBean
    private ProductRepository productRepository;

    @MockitoBean
    private ProductIntegrationEventPublisher productIntegrationEventPublisher;

    private Cache productsCache;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        productsCache = cacheManager.getCache(PRODUCTS_CACHE);
        assertThat(productsCache).isNotNull();
        productsCache.clear();

        categoryId = categoryManagementService.create(CategoryInput.builder()
                .name("Cache Category " + UUID.randomUUID())
                .enabled(true)
                .build());
    }

    @Test
    void shouldReadProductFromCacheOnSecondCall() {
        ProductDetailOutput product = createProduct(true, "Notebook X11");

        productsCache.clear();
        Mockito.clearInvocations(productRepository);

        ProductDetailOutput first = productQueryService.findById(product.getId());
        ProductDetailOutput second = productQueryService.findById(product.getId());

        assertThat(first.getName()).isEqualTo("Notebook X11");
        assertThat(second.getName()).isEqualTo("Notebook X11");
        Mockito.verify(productRepository, Mockito.times(1)).findById(product.getId());
        assertThat(productsCache.get(product.getId())).isNotNull();
    }

    @Test
    void shouldNotCacheProductCreatedAsDisabled() {
        ProductDetailOutput product = createProduct(false, "Notebook X11");

        assertThat(productsCache.get(product.getId())).isNull();
    }

    @Test
    void shouldRefreshCacheWhenUpdatingEnabledProduct() {
        ProductDetailOutput product = createProduct(true, "Notebook X11");

        productsCache.clear();
        productQueryService.findById(product.getId());

        ProductInput update = productInput(true, "Notebook X11 Updated", new BigDecimal("1200.00"));
        productManagementApplicationService.update(product.getId(), update);

        Mockito.clearInvocations(productRepository);

        ProductDetailOutput cached = productQueryService.findById(product.getId());

        assertThat(cached.getName()).isEqualTo("Notebook X11 Updated");
        assertThat(cached.getRegularPrice()).isEqualByComparingTo("1200.00");
        Mockito.verify(productRepository, Mockito.never()).findById(product.getId());
        assertThat(productsCache.get(product.getId())).isNotNull();
    }

    @Test
    void shouldEvictCacheWhenProductIsUpdatedAsDisabled() {
        ProductDetailOutput product = createProduct(true, "Notebook X11");

        productsCache.clear();
        productQueryService.findById(product.getId());
        assertThat(productsCache.get(product.getId())).isNotNull();

        productManagementApplicationService.update(product.getId(), productInput(false, "Notebook X11", new BigDecimal("1500.00")));

        assertThat(productsCache.get(product.getId())).isNull();

        Mockito.clearInvocations(productRepository);

        ProductDetailOutput stored = productQueryService.findById(product.getId());

        assertThat(stored.getEnabled()).isFalse();
        Mockito.verify(productRepository, Mockito.times(1)).findById(product.getId());
    }

    @Test
    void shouldEvictCacheWhenProductIsDisabled() {
        ProductDetailOutput product = createProduct(true, "Notebook X11");

        productsCache.clear();
        productQueryService.findById(product.getId());
        assertThat(productsCache.get(product.getId())).isNotNull();

        productManagementApplicationService.disable(product.getId());

        assertThat(productsCache.get(product.getId())).isNull();

        Mockito.clearInvocations(productRepository);

        ProductDetailOutput stored = productQueryService.findById(product.getId());

        assertThat(stored.getEnabled()).isFalse();
        Mockito.verify(productRepository, Mockito.times(1)).findById(product.getId());
    }

    private ProductDetailOutput createProduct(boolean enabled, String name) {
        return productManagementApplicationService.create(productInput(enabled, name, new BigDecimal("1500.00")));
    }

    private ProductInput productInput(boolean enabled, String name, BigDecimal regularPrice) {
        return ProductInput.builder()
                .name(name)
                .brand("Deep Diver")
                .description("A Gamer Notebook")
                .regularPrice(regularPrice)
                .salePrice(new BigDecimal("1000.00"))
                .enabled(enabled)
                .categoryId(categoryId)
                .build();
    }

}
