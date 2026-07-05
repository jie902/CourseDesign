package guat.lxy.smarshop.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import guat.lxy.smarshop.entity.Product;
import guat.lxy.smarshop.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String PRODUCT_LIST_PREFIX = "smartshop:product:list:";
    private static final String PRODUCT_LIST_PATTERN = "smartshop:product:list:*";

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public PageInfo<Product> findPage(Integer pageNum,
                                      Integer pageSize,
                                      Integer categoryId,
                                      String name,
                                      BigDecimal minPrice,
                                      BigDecimal maxPrice) {
        int currentPage = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = pageSize == null || pageSize < 1 ? 5 : pageSize;
        String key = buildListKey(currentPage, size, categoryId, name, minPrice, maxPrice);
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            log.info("Redis HIT: product page list key={}", key);
            @SuppressWarnings("unchecked")
            PageInfo<Product> pageInfo = (PageInfo<Product>) cached;
            return pageInfo;
        }

        log.info("Redis MISS: query MySQL product page list key={}", key);
        PageHelper.startPage(currentPage, size);
        PageInfo<Product> pageInfo = new PageInfo<>(
                productMapper.findByCondition(categoryId, clean(name), minPrice, maxPrice),
                5
        );
        redisTemplate.opsForValue().set(key, pageInfo, Duration.ofMinutes(5));
        return pageInfo;
    }

    @Cacheable(cacheNames = "product", key = "#id")
    public Product findById(Integer id) {
        log.info("Spring Cache MISS: query MySQL product detail id={}", id);
        return productMapper.findById(id);
    }

    public void add(Product product) {
        normalizeAndValidate(product);
        productMapper.insert(product);
        clearListCache();
    }

    @CacheEvict(cacheNames = "product", key = "#product.id")
    public void update(Product product) {
        normalizeAndValidate(product);
        productMapper.update(product);
        clearListCache();
    }

    @CacheEvict(cacheNames = "product", key = "#id")
    public void deleteById(Integer id) {
        productMapper.deleteById(id);
        clearListCache();
    }

    private void normalizeAndValidate(Product product) {
        if (!StringUtils.hasText(product.getName())) {
            throw new IllegalArgumentException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("商品价格不能为负数");
        }
        if (product.getCatId() == null) {
            throw new IllegalArgumentException("商品分类不能为空");
        }
        if (!StringUtils.hasText(product.getPhotoUrl())) {
            product.setPhotoUrl("/img/default-product.svg");
        }
        if (product.getReleaseDate() == null) {
            product.setReleaseDate(LocalDate.now());
        }
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String buildListKey(Integer pageNum,
                                Integer pageSize,
                                Integer categoryId,
                                String name,
                                BigDecimal minPrice,
                                BigDecimal maxPrice) {
        return PRODUCT_LIST_PREFIX
                + "page=" + pageNum
                + ":size=" + pageSize
                + ":cat=" + (categoryId == null ? "" : categoryId)
                + ":name=" + (clean(name) == null ? "" : clean(name))
                + ":min=" + (minPrice == null ? "" : minPrice)
                + ":max=" + (maxPrice == null ? "" : maxPrice);
    }

    private void clearListCache() {
        log.info("Clear Redis cache: product page list");
        Set<String> productKeys = redisTemplate.keys(PRODUCT_LIST_PATTERN);
        if (productKeys != null && !productKeys.isEmpty()) {
            redisTemplate.delete(productKeys);
        }
    }
}
