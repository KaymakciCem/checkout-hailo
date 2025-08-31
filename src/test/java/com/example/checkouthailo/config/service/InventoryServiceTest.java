package com.example.checkouthailo.config.service;

import com.example.checkouthailo.entity.Item;
import com.example.checkouthailo.repository.ItemRepository;
import com.example.checkouthailo.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private InventoryService inventoryService;

    private List<Item> testItems;
    private Item apple;
    private Item banana;

    @BeforeEach
    void setUp() {
        apple = new Item();
        apple.setId(1L);
        apple.setName("Apple");
        apple.setUnitPrice(new BigDecimal("0.50"));
        apple.setOfferQuantity(3);
        apple.setOfferPrice(new BigDecimal("1.30"));

        banana = new Item();
        banana.setId(2L);
        banana.setName("Banana");
        banana.setUnitPrice(new BigDecimal("0.50"));
        banana.setOfferQuantity(3);
        banana.setOfferPrice(new BigDecimal("1.30"));

        testItems = Arrays.asList(apple, banana);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void loadInventoryOnStartup_LoadsItemsToRedis() {
        // Given
        when(itemRepository.findAll()).thenReturn(testItems);

        // When
        inventoryService.loadInventoryOnStartup();

        // Then
        verify(redisTemplate).delete("inventory:all");
        verify(valueOperations).set("inventory:all", testItems, 24L, TimeUnit.HOURS);
    }

    @Test
    void getAllItems_FromRedisCache_ReturnsCachedItems() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(testItems);

        // When
        List<Item> result = inventoryService.getAllItems();

        // Then
        assertEquals(testItems, result);
        verify(itemRepository, never()).findAll();
    }

    @Test
    void getAllItems_CacheMiss_LoadsFromDatabase() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(null);
        when(itemRepository.findAll()).thenReturn(testItems);

        // When
        List<Item> result = inventoryService.getAllItems();

        // Then
        assertEquals(testItems, result);
        verify(itemRepository).findAll();
        verify(valueOperations).set("inventory:all", testItems, 24L, TimeUnit.HOURS);
    }

    @Test
    void getItemById_ItemExists_ReturnsItem() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(testItems);

        // When
        Optional<Item> result = inventoryService.getItemById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(apple, result.get());
    }

    @Test
    void getItemById_ItemNotExists_ReturnsEmpty() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(testItems);

        // When
        Optional<Item> result = inventoryService.getItemById(999L);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void getItemByName_ItemExists_ReturnsItem() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(testItems);

        // When
        Optional<Item> result = inventoryService.getItemByName("Apple");

        // Then
        assertTrue(result.isPresent());
        assertEquals(apple, result.get());
    }

    @Test
    void getItemByName_CaseInsensitive_ReturnsItem() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(testItems);

        // When
        Optional<Item> result = inventoryService.getItemByName("APPLE");

        // Then
        assertTrue(result.isPresent());
        assertEquals(apple, result.get());
    }

    @Test
    void getItemByName_ItemNotExists_ReturnsEmpty() {
        // Given
        when(valueOperations.get("inventory:all")).thenReturn(testItems);

        // When
        Optional<Item> result = inventoryService.getItemByName("Orange");

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void saveItem_NewItem_SavesAndReloadsCache() {
        // Given
        Item newItem = new Item();
        newItem.setName("Orange");
        newItem.setUnitPrice(new BigDecimal("0.70"));

        Item savedItem = new Item();
        savedItem.setId(3L);
        savedItem.setName("Orange");
        savedItem.setUnitPrice(new BigDecimal("0.70"));

        when(itemRepository.save(newItem)).thenReturn(savedItem);
        when(itemRepository.findAll()).thenReturn(Arrays.asList(apple, banana, savedItem));

        // When
        Item result = inventoryService.saveItem(newItem);

        // Then
        assertEquals(savedItem, result);
        verify(itemRepository).save(newItem);
        verify(valueOperations).set(eq("inventory:all"), any(List.class), eq(24L), eq(TimeUnit.HOURS));
    }

    @Test
    void reloadCache_ReloadsFromDatabase() {
        // Given
        when(itemRepository.findAll()).thenReturn(testItems);

        // When
        inventoryService.reloadCache();

        // Then
        verify(itemRepository).findAll();
        verify(valueOperations).set("inventory:all", testItems, 24L, TimeUnit.HOURS);
    }
}
