package com.example.checkouthailo.service;

import com.example.checkouthailo.entity.Item;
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
        List<Item> items = itemRepository.findAll();

        // Clear existing cache
        redisTemplate.delete(INVENTORY_ALL_KEY);

        // Cache all items as a single object - much more efficient!
        redisTemplate.opsForValue().set(INVENTORY_ALL_KEY, items, INVENTORY_CACHE_HOURS, TimeUnit.HOURS);

        log.info("Inventory cache loaded successfully with {} items", items.size());
    }
    
    @SuppressWarnings("unchecked")
    public List<Item> getAllItems() {
        // Try to get from Redis first
        List<Item> cachedItems = (List<Item>) redisTemplate.opsForValue().get(INVENTORY_ALL_KEY);

        if (cachedItems != null) {
            log.debug("Loading all items from Redis cache");
            return cachedItems;
        }

        // Fallback to database and cache the result
        log.debug("Loading all items from database and caching");
        List<Item> items = itemRepository.findAll();
        redisTemplate.opsForValue().set(INVENTORY_ALL_KEY, items, INVENTORY_CACHE_HOURS, TimeUnit.HOURS);

        return items;
    }
    
    public Optional<Item> getItemById(Long id) {
        // Get all items from cache and search by ID
        List<Item> allItems = getAllItems();

        return allItems.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }
    
    public Optional<Item> getItemByName(String name) {
        // Get all items from cache and search by name
        List<Item> allItems = getAllItems();

        return allItems.stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst();
    }
    
    public Item saveItem(Item item) {
        log.info("Saving new item: {} and reloading Redis cache", item.getName());
        Item savedItem = itemRepository.save(item);

        // Reload cache after saving
        reloadCache();

        return savedItem;
    }
    
    public void reloadCache() {
        log.info("Manually reloading inventory Redis cache");

        // Simply reload the single cached object
        List<Item> items = itemRepository.findAll();
        redisTemplate.opsForValue().set(INVENTORY_ALL_KEY, items, INVENTORY_CACHE_HOURS, TimeUnit.HOURS);

        log.info("Inventory cache reloaded with {} items", items.size());
    }
}
