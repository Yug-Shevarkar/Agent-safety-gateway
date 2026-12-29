package com.example.Agent_safety_gateway.limits;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

class CallLimiterTest {

    private final Map<String, Long> store = new HashMap<>();
    private CallLimiter limiter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        when(values.increment(anyString()))
                .thenAnswer(call -> store.merge(call.getArgument(0), 1L, Long::sum));
        limiter = new CallLimiter(redis);
    }

    @Test
    void stopsTheFourthSameCallEvenWithANewReason() {
        for (int i = 1; i <= 3; i++) {
            assertTrue(limiter.allow("refundOrder", Map.of("orderId", 101, "amount", 50, "reason", "r" + i)));
        }
        assertFalse(limiter.allow("refundOrder", Map.of("orderId", 101, "amount", 50, "reason", "new")));
    }

    @Test
    void stopsTheEleventhCallInAMinute() {
        for (int i = 1; i <= 10; i++) {
            assertTrue(limiter.allow("getOrder", Map.of("orderId", i)));
        }
        assertFalse(limiter.allow("getOrder", Map.of("orderId", 11)));
    }
}
