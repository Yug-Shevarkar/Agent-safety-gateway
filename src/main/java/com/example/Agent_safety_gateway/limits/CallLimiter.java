package com.example.Agent_safety_gateway.limits;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CallLimiter {

    private static final int MAX_CALLS_PER_MINUTE = 10;
    private static final int MAX_SAME_CALLS = 3;

    private final StringRedisTemplate redis;

    public CallLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean allow(String tool, Map<String, Object> arguments) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = auth == null ? "anonymous" : auth.getName();

        if (count("rate:" + user, Duration.ofMinutes(1)) > MAX_CALLS_PER_MINUTE) {
            return false;
        }
        String same = "same:" + user + ":" + tool + ":" + signature(arguments);
        return count(same, Duration.ofMinutes(10)) <= MAX_SAME_CALLS;
    }

    // The counter starts with an expiry time, then goes up by one on each call
    private long count(String key, Duration window) {
        redis.opsForValue().setIfAbsent(key, "0", window);
        return redis.opsForValue().increment(key);
    }

    // "reason" is left out, so rewording it does not make a new call
    private String signature(Map<String, Object> arguments) {
        Map<String, String> sorted = new TreeMap<>();
        arguments.forEach((name, value) -> {
            if (!name.equals("reason")) {
                sorted.put(name, value instanceof Number
                        ? new BigDecimal(value.toString()).stripTrailingZeros().toPlainString()
                        : String.valueOf(value));
            }
        });
        return sorted.toString();
    }
}
