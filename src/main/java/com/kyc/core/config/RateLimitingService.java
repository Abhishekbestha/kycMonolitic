package com.kyc.core.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiting Service using Bucket4j
 * Issue 1 - Rate Limit Header in Generate Token
 *
 * Implements dual-layer rate limiting:
 * - Per IP address: 5 requests per minute
 * - Per client code: 5 requests per minute
 *
 * Uses token bucket algorithm with automatic refill
 */
@Service
public class RateLimitingService {

    // Rate limit configuration: 5 requests per minute
    private static final int RATE_LIMIT_CAPACITY = 5;
    private static final Duration RATE_LIMIT_REFILL_DURATION = Duration.ofMinutes(1);

    // Bucket expiration: Remove unused buckets after 10 minutes
    private static final long BUCKET_EXPIRATION_MS = 600_000; // 10 minutes

    // Storage for rate limit buckets
    private final Map<String, BucketWithTimestamp> ipBuckets = new ConcurrentHashMap<>();
    private final Map<String, BucketWithTimestamp> clientBuckets = new ConcurrentHashMap<>();

    /**
     * Check if request from given IP address is allowed
     * @param ipAddress Client IP address
     * @return RateLimitResult with allowance status and tokens remaining
     */
    public RateLimitResult checkIpRateLimit(String ipAddress) {
        if (ipAddress == null || ipAddress.isEmpty()) {
            return new RateLimitResult(true, RATE_LIMIT_CAPACITY, 0);
        }

        cleanupExpiredBuckets();
        Bucket bucket = resolveBucket(ipBuckets, ipAddress);
        return consumeToken(bucket);
    }

    /**
     * Check if request from given client code is allowed
     * @param clientCode Client identifier
     * @return RateLimitResult with allowance status and tokens remaining
     */
    public RateLimitResult checkClientRateLimit(String clientCode) {
        if (clientCode == null || clientCode.isEmpty()) {
            return new RateLimitResult(true, RATE_LIMIT_CAPACITY, 0);
        }

        cleanupExpiredBuckets();
        Bucket bucket = resolveBucket(clientBuckets, clientCode);
        return consumeToken(bucket);
    }

    /**
     * Resolve or create bucket for given key
     */
    private Bucket resolveBucket(Map<String, BucketWithTimestamp> bucketMap, String key) {
        BucketWithTimestamp bucketWithTimestamp = bucketMap.get(key);

        if (bucketWithTimestamp == null) {
            Bucket newBucket = createNewBucket();
            bucketWithTimestamp = new BucketWithTimestamp(newBucket);
            bucketMap.put(key, bucketWithTimestamp);
        } else {
            // Update last access time
            bucketWithTimestamp.updateAccessTime();
        }

        return bucketWithTimestamp.getBucket();
    }

    /**
     * Create a new bucket with configured limits
     */
    private Bucket createNewBucket() {
        // Refill: Add 5 tokens every minute
        Refill refill = Refill.intervally(RATE_LIMIT_CAPACITY, RATE_LIMIT_REFILL_DURATION);

        // Bandwidth: Maximum 5 tokens (5 requests per minute)
        Bandwidth limit = Bandwidth.classic(RATE_LIMIT_CAPACITY, refill);

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Try to consume one token from bucket
     */
    private RateLimitResult consumeToken(Bucket bucket) {
        boolean allowed = bucket.tryConsume(1);
        long availableTokens = bucket.getAvailableTokens();
        long resetTimeSeconds = System.currentTimeMillis() / 1000 + RATE_LIMIT_REFILL_DURATION.getSeconds();

        return new RateLimitResult(allowed, availableTokens, resetTimeSeconds);
    }

    /**
     * Clean up expired buckets to prevent memory leaks
     */
    private void cleanupExpiredBuckets() {
        long currentTime = System.currentTimeMillis();

        // Clean IP buckets
        ipBuckets.entrySet().removeIf(entry ->
            currentTime - entry.getValue().getLastAccessTime() > BUCKET_EXPIRATION_MS
        );

        // Clean client buckets
        clientBuckets.entrySet().removeIf(entry ->
            currentTime - entry.getValue().getLastAccessTime() > BUCKET_EXPIRATION_MS
        );
    }

    /**
     * Get rate limit configuration
     */
    public int getRateLimitCapacity() {
        return RATE_LIMIT_CAPACITY;
    }

    /**
     * Wrapper class to track bucket last access time
     */
    private static class BucketWithTimestamp {
        private final Bucket bucket;
        private long lastAccessTime;

        public BucketWithTimestamp(Bucket bucket) {
            this.bucket = bucket;
            this.lastAccessTime = System.currentTimeMillis();
        }

        public Bucket getBucket() {
            return bucket;
        }

        public long getLastAccessTime() {
            return lastAccessTime;
        }

        public void updateAccessTime() {
            this.lastAccessTime = System.currentTimeMillis();
        }
    }

    /**
     * Rate limit check result
     */
    public static class RateLimitResult {
        private final boolean allowed;
        private final long remainingTokens;
        private final long resetTimeSeconds;

        public RateLimitResult(boolean allowed, long remainingTokens, long resetTimeSeconds) {
            this.allowed = allowed;
            this.remainingTokens = remainingTokens;
            this.resetTimeSeconds = resetTimeSeconds;
        }

        public boolean isAllowed() {
            return allowed;
        }

        public long getRemainingTokens() {
            return remainingTokens;
        }

        public long getResetTimeSeconds() {
            return resetTimeSeconds;
        }
    }
}
