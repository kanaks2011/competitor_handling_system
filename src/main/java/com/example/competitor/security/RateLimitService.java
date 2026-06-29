package com.example.competitor.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimitService {

    private static final long WINDOW_SECONDS = 60L;

    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public boolean tryConsume(String key, int limit) {
        long window = Instant.now().getEpochSecond() / WINDOW_SECONDS;
        String bucketKey = key + ":" + window;
        WindowCounter counter = counters.computeIfAbsent(bucketKey, ignored -> new WindowCounter(window));

        if (counter.window() != window) {
            counter = new WindowCounter(window);
            counters.put(bucketKey, counter);
        }

        cleanupIfNeeded(window);

        return counter.count().incrementAndGet() <= limit;
    }

    private void cleanupIfNeeded(long currentWindow) {
        if (counters.size() < 10_000) {
            return;
        }
        Iterator<Map.Entry<String, WindowCounter>> iterator = counters.entrySet().iterator();
        while (iterator.hasNext()) {
            if (counters.size() <= 5_000) {
                break;
            }
            Map.Entry<String, WindowCounter> entry = iterator.next();
            if (entry.getValue().window() < currentWindow - 1) {
                iterator.remove();
            }
        }
    }

    private record WindowCounter(long window, AtomicInteger count) {
        private WindowCounter(long window) {
            this(window, new AtomicInteger(0));
        }
    }
}
