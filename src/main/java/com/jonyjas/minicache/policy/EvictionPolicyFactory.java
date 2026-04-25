package com.jonyjas.minicache.policy;

import com.jonyjas.minicache.LFU.LFUEviction;
import com.jonyjas.minicache.LRU.LRUEviction;

public class EvictionPolicyFactory {
    public static <K, V> IEvictionPolicy<K, V> createEvictionPolicy(EvictionPolicy policy) {
        switch (policy) {
            case LRU:
                return new LRUEviction<>();
            case LFU:
                return new LFUEviction<>();
            default:
                throw new IllegalArgumentException("Unsupported eviction policy: " + policy);
        }
    }
}
