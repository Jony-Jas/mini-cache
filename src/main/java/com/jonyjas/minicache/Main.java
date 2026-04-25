package com.jonyjas.minicache;

import java.util.Optional;

import com.jonyjas.minicache.policy.EvictionPolicy;
import com.jonyjas.minicache.repository.CacheRepository;
import com.jonyjas.minicache.repository.InMemoryRepository;

public class Main {

    public static void main(String[] args) {
        System.out.println("Mini Cache TTL demo");

        CacheRepository<String, String> repo = new InMemoryRepository<>(3);
        try (CacheManager<String, String> cache = new CacheManager<>(EvictionPolicy.LRU, repo)) {
            log("Putting a permanent entry: user:1 -> Alice");
            cache.put("user:1", "Alice");

            log("Putting a TTL entry: session:1 -> token-abc (ttl=1200ms)");
            cache.put("session:1", "token-abc", 1200);

            logValue("Immediate read user:1", cache.get("user:1"));
            logValue("Immediate read session:1", cache.get("session:1"));

            sleep(700);
            log("700ms later");
            logValue("Read session:1 before expiry", cache.get("session:1"));

            sleep(700);
            log("1400ms later");
            logValue("Read session:1 after expiry", cache.get("session:1"));
            logValue("Read user:1 after session expiry", cache.get("user:1"));

            log("Re-inserting session:1 without TTL");
            cache.put("session:1", "token-refreshed");
            logValue("Read session:1 after reinsert", cache.get("session:1"));

            sleep(1300);
            log("1300ms after reinsert");
            logValue("Read session:1 after waiting again", cache.get("session:1"));
        }
    }

    private static void log(String message) {
        System.out.println("[demo] " + message);
    }

    private static void logValue(String label, Optional<String> value) {
        System.out.println("[demo] " + label + " => " + value.orElse("Not found"));
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Demo interrupted", e);
        }
    }
}
