package com.kyc.utils.config;

import jakarta.annotation.PostConstruct;
import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;
import org.springframework.stereotype.Service;

@Service
public class CacheService {

    private Cache<Long, String> myCache;

    @PostConstruct
    public void init() {
        CacheManager cacheManager = CacheManagerBuilder.newCacheManagerBuilder().build(true);

        myCache = cacheManager.createCache("myCache",
                CacheConfigurationBuilder.newCacheConfigurationBuilder(Long.class, String.class, ResourcePoolsBuilder.heap(100)));
    }

    public void clearCache() {
        if (myCache != null) {
            myCache.clear();
            System.out.println("Cache cleared.");
        } else {
            System.out.println("Cache not initialized.");
        }
    }
}