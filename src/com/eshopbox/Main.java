package com.eshopbox;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    private static final int LIMIT = 10;
    private static final int TOTAL_CALLS = 100;

    public static void main(String[] args) throws InterruptedException {
        RateLimiter limiter = new SlidingWindowRateLimiter(LIMIT);

        AtomicInteger allowed = new AtomicInteger();
        AtomicInteger blocked = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(TOTAL_CALLS);

        for (int i = 0; i < TOTAL_CALLS; i++) {
            pool.submit(() -> {
                if (limiter.allowRequest()) {
                    allowed.incrementAndGet();
                } else {
                    blocked.incrementAndGet();
                }
            });
        }

        pool.shutdown();
        if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }

        System.out.println("Allowed: " + allowed.get());
        System.out.println("Blocked: " + blocked.get());
    }
}
