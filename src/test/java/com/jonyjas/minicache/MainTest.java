package com.jonyjas.minicache;

import com.jonyjas.minicache.policy.EvictionPolicy;
import com.jonyjas.minicache.repository.CacheRepository;
import com.jonyjas.minicache.repository.InMemoryRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void mainRunsWithoutThrowing() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }

    @Test
    void lruEvictionUsesPolicyDecisionWhenInsertNeedsSpace() {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LRU, cacheRepository);

        cacheManager.put("A", "1");
        cacheManager.put("B", "2");
        cacheManager.get("A");
        cacheManager.put("C", "3");

        assertTrue(cacheManager.get("A").isPresent());
        assertFalse(cacheManager.get("B").isPresent());
        assertEquals("3", cacheManager.get("C").orElseThrow());
    }

    @Test
    void updatingExistingKeyDoesNotEvictAnotherEntry() {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LRU, cacheRepository);

        cacheManager.put("A", "1");
        cacheManager.put("B", "2");
        cacheManager.put("A", "1-updated");

        assertEquals("1-updated", cacheManager.get("A").orElseThrow());
        assertEquals("2", cacheManager.get("B").orElseThrow());
    }

    @Test
    void lfuRemovalHookKeepsPolicyStateConsistentAcrossEvictions() {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LFU, cacheRepository);

        cacheManager.put("A", "1");
        cacheManager.put("B", "2");
        cacheManager.get("A");
        cacheManager.put("C", "3");
        cacheManager.put("D", "4");

        assertTrue(cacheManager.get("A").isPresent());
        assertFalse(cacheManager.get("B").isPresent());
        assertFalse(cacheManager.get("C").isPresent());
        assertTrue(cacheManager.get("D").isPresent());
    }
}
