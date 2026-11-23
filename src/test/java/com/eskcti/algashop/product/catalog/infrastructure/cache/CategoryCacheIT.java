package com.eskcti.algashop.product.catalog.infrastructure.cache;

import com.eskcti.algashop.product.catalog.application.PageModel;
import com.eskcti.algashop.product.catalog.application.category.management.CategoryInput;
import com.eskcti.algashop.product.catalog.application.category.management.CategoryManagementService;
import com.eskcti.algashop.product.catalog.application.category.query.CategoryDetailOutput;
import com.eskcti.algashop.product.catalog.application.category.query.CategoryFilter;
import com.eskcti.algashop.product.catalog.application.category.query.CategoryQueryService;
import com.eskcti.algashop.product.catalog.domain.model.category.CategoryRepository;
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
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.cache.type=redis")
@Import({ TestcontainerMongoDBConfig.class, TestcontainerRedisConfig.class,
        TestRedisImmediateWritesCacheConfig.class, MockJwtDecoderConfig.class })
class CategoryCacheIT {

    private static final String CATEGORIES_CACHE = "algashop:categories:v1";
    private static final String CATEGORIES_FILTER_CACHE = "algashop:categories-filter:v1";
    private static final String DEFAULT_FILTER_KEY = "default";

    @Autowired
    private CategoryQueryService categoryQueryService;

    @Autowired
    private CategoryManagementService categoryManagementService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoSpyBean
    private CategoryRepository categoryRepository;

    private Cache categoriesCache;
    private Cache categoriesFilterCache;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        categoriesCache = cacheManager.getCache(CATEGORIES_CACHE);
        categoriesFilterCache = cacheManager.getCache(CATEGORIES_FILTER_CACHE);
        assertThat(categoriesCache).isNotNull();
        assertThat(categoriesFilterCache).isNotNull();
        categoriesCache.clear();
        categoriesFilterCache.clear();

        categoryId = categoryManagementService.create(CategoryInput.builder()
                .name("Cache Category " + UUID.randomUUID())
                .enabled(true)
                .build());
    }

    @Test
    void shouldReadCategoryFromCacheOnSecondCall() {
        Mockito.clearInvocations(categoryRepository);

        CategoryDetailOutput first = categoryQueryService.findById(categoryId);
        CategoryDetailOutput second = categoryQueryService.findById(categoryId);

        assertThat(second.getName()).isEqualTo(first.getName());
        Mockito.verify(categoryRepository, Mockito.times(1)).findById(categoryId);
        assertThat(categoriesCache.get(categoryId)).isNotNull();
    }

    @Test
    void shouldCacheDefaultCategoryFilter() {
        categoryQueryService.filter(CategoryFilter.defaultFilter());

        assertThat(categoriesFilterCache.get(DEFAULT_FILTER_KEY)).isNotNull();
    }

    @Test
    void shouldNotCacheNonDefaultCategoryFilter() {
        CategoryFilter filter = CategoryFilter.defaultFilter();
        filter.setName("Not Default");

        categoryQueryService.filter(filter);

        assertThat(categoriesFilterCache.get(DEFAULT_FILTER_KEY)).isNull();
    }

    @Test
    void shouldEvictCategoryCachesWhenCategoryIsUpdated() {
        categoryQueryService.findById(categoryId);
        categoryQueryService.filter(CategoryFilter.defaultFilter());
        assertThat(categoriesCache.get(categoryId)).isNotNull();
        assertThat(categoriesFilterCache.get(DEFAULT_FILTER_KEY)).isNotNull();

        categoryManagementService.update(categoryId, CategoryInput.builder()
                .name("Updated Category")
                .enabled(true)
                .build());

        assertThat(categoriesCache.get(categoryId)).isNull();
        assertThat(categoriesFilterCache.get(DEFAULT_FILTER_KEY)).isNull();

        Mockito.clearInvocations(categoryRepository);

        CategoryDetailOutput updated = categoryQueryService.findById(categoryId);

        assertThat(updated.getName()).isEqualTo("Updated Category");
        Mockito.verify(categoryRepository, Mockito.times(1)).findById(categoryId);
    }

    @Test
    void shouldEvictDefaultFilterCacheWhenCategoryIsCreated() {
        categoryQueryService.filter(CategoryFilter.defaultFilter());
        assertThat(categoriesFilterCache.get(DEFAULT_FILTER_KEY)).isNotNull();

        categoryManagementService.create(CategoryInput.builder()
                .name("Another Category")
                .enabled(true)
                .build());

        assertThat(categoriesFilterCache.get(DEFAULT_FILTER_KEY)).isNull();
    }

    @Test
    void shouldRepopulateCategoryCacheAfterEviction() {
        categoryQueryService.findById(categoryId);
        categoriesCache.evict(categoryId);
        assertThat(categoriesCache.get(categoryId)).isNull();

        PageModel<CategoryDetailOutput> page = categoryQueryService.filter(CategoryFilter.defaultFilter());
        assertThat(page.getContent()).isNotEmpty();

        CategoryDetailOutput reloaded = categoryQueryService.findById(categoryId);
        assertThat(reloaded).isNotNull();
        assertThat(categoriesCache.get(categoryId)).isNotNull();
    }

}
