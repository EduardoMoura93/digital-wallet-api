package com.fintech.wallet.service;

import com.fintech.wallet.domain.Wallet;
import com.fintech.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final StringRedisTemplate redisTemplate;

    public Wallet getByUserId(Long userId) {

        String key = "wallet:balance:" + userId;

        String cachedBalance = redisTemplate.opsForValue().get(key);

        if (cachedBalance != null) {
            Wallet wallet = new Wallet();
            wallet.setUserId(userId);
            wallet.setBalance(new BigDecimal(cachedBalance));
            return wallet;
        }

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow();

        redisTemplate.opsForValue().set(
                key,
                wallet.getBalance().toString(),
                10,
                TimeUnit.MINUTES
        );

        return wallet;
    }
}