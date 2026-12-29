package com.example.Agent_safety_gateway.agent;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ModelRetryTest {

    private final AtomicInteger attempts = new AtomicInteger();

    private String busyOnce() {
        if (attempts.incrementAndGet() == 1) {
            throw new RuntimeException("Failed", new IllegalStateException("429 RESOURCE_EXHAUSTED"));
        }
        return "ok";
    }

    @Test
    void retriesARateLimit() {
        assertEquals("ok", ModelRetry.call(this::busyOnce, () -> true, 1));
        assertEquals(2, attempts.get());
    }

    @Test
    void neverRetriesAfterAToolHasRun() {
        assertThrows(RuntimeException.class, () -> ModelRetry.call(this::busyOnce, () -> false, 1));
        assertEquals(1, attempts.get());
    }
}
