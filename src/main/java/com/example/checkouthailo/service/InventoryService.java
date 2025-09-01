package com.example.checkouthailo.service;

import com.example.checkouthailo.entity.Product;
import com.example.checkouthailo.repository.ItemRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ItemRepository itemRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String INVENTORY_ALL_KEY = "inventory:all";
    private static final long INVENTORY_CACHE_HOURS = 24;

    @PostConstruct
    public void loadInventoryOnStartup() {
        log.info("Loading inventory into Redis cache on startup...");
        List<Product> items = itemRepository.findAll();

        // Clear existing cache
        redisTemplate.delete(INVENTORY_ALL_KEY);

        // Cache all items as a single object - much more efficient!
        redisTemplate.opsForValue().set(INVENTORY_ALL_KEY, items, INVENTORY_CACHE_HOURS, TimeUnit.HOURS);

        log.info("Inventory cache loaded successfully with {} items", items.size());
    }
    
    @SuppressWarnings("unchecked")
    public List<Product> getAllItems() {
        // Try to get from Redis first
        List<Product> cachedItems = (List<Product>) redisTemplate.opsForValue().get(INVENTORY_ALL_KEY);

        if (cachedItems != null) {
            log.debug("Loading all items from Redis cache");
            return cachedItems;
        }

        // Fallback to database and cache the result
        log.debug("Loading all items from database and caching");
        List<Product> items = itemRepository.findAll();
        redisTemplate.opsForValue().set(INVENTORY_ALL_KEY, items, INVENTORY_CACHE_HOURS, TimeUnit.HOURS);

        return items;
    }
    
    public Optional<Product> getItemById(Long id) {
        // Get all items from cache and search by ID
        List<Product> allItems = getAllItems();

        return allItems.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }
    
    public Optional<Product> getItemByName(String name) {
        // Get all items from cache and search by name
        List<Product> allItems = getAllItems();

        return allItems.stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst();
    }
    
    public Product saveItem(Product item) {
        log.info("Saving new item: {} and reloading Redis cache", item.getName());
        Product savedItem = itemRepository.save(item);

        // Reload cache after saving
        reloadCache();

        return savedItem;
    }
    
    public void reloadCache() {
        log.info("Manually reloading inventory Redis cache");

        // Simply reload the single cached object
        List<Product> items = itemRepository.findAll();
        redisTemplate.opsForValue().set(INVENTORY_ALL_KEY, items, INVENTORY_CACHE_HOURS, TimeUnit.HOURS);

        log.info("Inventory cache reloaded with {} items", items.size());
    }
}
