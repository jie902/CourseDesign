package guat.lxy.smarshop.service;

import guat.lxy.smarshop.entity.Category;
import guat.lxy.smarshop.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final String CATEGORY_LIST_KEY = "smartshop:category:list";
    private static final String PRODUCT_LIST_PATTERN = "smartshop:product:list:*";

    private final CategoryMapper categoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @SuppressWarnings("unchecked")
    public List<Category> findAll() {
        Object cached = redisTemplate.opsForValue().get(CATEGORY_LIST_KEY);
        if (cached != null) {
            log.info("Redis HIT: category list");
            return (List<Category>) cached;
        }
        log.info("Redis MISS: query MySQL category list");
        List<Category> categories = categoryMapper.findAll();
        redisTemplate.opsForValue().set(CATEGORY_LIST_KEY, categories, Duration.ofMinutes(10));
        return categories;
    }

    public Category findById(Integer id) {
        log.info("Query MySQL category detail, id={}", id);
        return categoryMapper.findById(id);
    }

    public void add(Category category) {
        validate(category);
        categoryMapper.insert(category);
        clearCache();
    }

    public void update(Category category) {
        validate(category);
        categoryMapper.update(category);
        clearCache();
    }

    public void deleteById(Integer id) {
        categoryMapper.deleteById(id);
        clearCache();
    }

    private void validate(Category category) {
        if (!StringUtils.hasText(category.getName())) {
            throw new IllegalArgumentException("分类名称不能为空");
        }
    }

    private void clearCache() {
        log.info("Clear Redis cache: category list and product list");
        redisTemplate.delete(CATEGORY_LIST_KEY);
        Set<String> productKeys = redisTemplate.keys(PRODUCT_LIST_PATTERN);
        if (productKeys != null && !productKeys.isEmpty()) {
            redisTemplate.delete(productKeys);
        }
    }
}
