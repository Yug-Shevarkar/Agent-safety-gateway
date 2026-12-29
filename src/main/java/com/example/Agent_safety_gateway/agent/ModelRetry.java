package com.example.Agent_safety_gateway.agent;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

// Retries a "429 Too Many Requests" from the model, but only while it is safe to
final class ModelRetry {

    private ModelRetry() {
    }

    static <T> T call(Supplier<T> modelCall, BooleanSupplier safeToRetry, long firstDelayMillis) {
        long delay = firstDelayMillis;
        for (int attempt = 1; ; attempt++) {
            try {
                return modelCall.get();
            } catch (RuntimeException e) {
                if (attempt == 3 || !isRateLimit(e) || !safeToRetry.getAsBoolean()) {
                    throw e;
                }
                sleep(delay);
                delay *= 2;
            }
        }
    }

    static boolean isRateLimit(Throwable error) {
        for (Throwable e = error; e != null; e = e.getCause()) {
            String text = String.valueOf(e.getMessage());
            if (text.startsWith("429") || text.contains("RESOURCE_EXHAUSTED") || text.contains("Too Many Requests")) {
                return true;
            }
        }
        return false;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting to retry", e);
        }
    }
}
