package com.marcptr.cv.service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.springframework.stereotype.Component;

/** Simple in-memory rate limiter for the public contact endpoint. */
@Component
public class ContactRateLimiter {

    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_MILLIS = 10 * 60 * 1000L;
    private static final long CLEANUP_INTERVAL = 256;

    private final Map<String, Window> windows = new HashMap<>();
    private long checks;

    public synchronized Result check(String clientIp) {
        long now = System.currentTimeMillis();
        Window window = windows.get(clientIp);

        if (window == null || now - window.startedAt() >= WINDOW_MILLIS) {
            windows.put(clientIp, new Window(now, 1));
            cleanupOccasionally(now);
            return new Result(true, 0);
        }

        if (window.requests() >= MAX_REQUESTS) {
            long retryAfter = Math.max(1, (WINDOW_MILLIS - (now - window.startedAt()) + 999) / 1000);
            return new Result(false, retryAfter);
        }

        windows.put(clientIp, new Window(window.startedAt(), window.requests() + 1));
        cleanupOccasionally(now);
        return new Result(true, 0);
    }

    private void cleanupOccasionally(long now) {
        checks++;
        if (checks % CLEANUP_INTERVAL != 0) {
            return;
        }

        Iterator<Window> iterator = windows.values().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().startedAt() >= WINDOW_MILLIS) {
                iterator.remove();
            }
        }
    }

    private record Window(long startedAt, int requests) {}

    public record Result(boolean allowed, long retryAfterSeconds) {}
}
