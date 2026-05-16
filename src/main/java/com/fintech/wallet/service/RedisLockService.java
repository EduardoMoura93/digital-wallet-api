package com.fintech.wallet.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisLockService {

    private final StringRedisTemplate redisTemplate;

    public boolean lock(Long userId) {
        String key = "lock:user:" + userId;

        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(
                        key,
                        "locked",
                        Duration.ofSeconds(10)
                );

        return Boolean.TRUE.equals(success);
    }

    public void unlock(Long userId) {
        String key = "lock:user:" + userId;
        redisTemplate.delete(key);
    }
}