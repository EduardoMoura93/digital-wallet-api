package com.fintech.wallet.service;

import com.fintech.wallet.domain.Transaction;
import com.fintech.wallet.domain.Wallet;
import com.fintech.wallet.dto.event.TransferCompletedEvent;
import com.fintech.wallet.repository.TransactionRepository;
import com.fintech.wallet.repository.WalletRepository;
import com.fintech.wallet.request.TransferRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final RedisLockService redisLockService;
    private final StringRedisTemplate redisTemplate;
    private final KafkaProducerService kafkaProducerService;

    @Transactional
    public void transfer(TransferRequest request) {

        boolean locked = redisLockService.lock(request.fromUserId());

        if (!locked) {
            throw new RuntimeException("Wallet is locked");
        }

        try{
            Wallet sender = walletRepository.findByUserId(request.fromUserId())
                    .orElseThrow();

            Wallet receiver = walletRepository.findByUserId(request.toUserId())
                    .orElseThrow();

            if (sender.getBalance().compareTo(request.amount()) < 0) {
                throw new RuntimeException("Insufficient balance");
            }

            sender.setBalance(
                    sender.getBalance().subtract(request.amount())
            );

            receiver.setBalance(
                    receiver.getBalance().add(request.amount())
            );

            walletRepository.save(sender);
            walletRepository.save(receiver);

            redisTemplate.delete("wallet:balance:" + request.fromUserId());
            redisTemplate.delete("wallet:balance:" + request.toUserId());

            Transaction transaction = new Transaction();
            transaction.setFromUserId(request.fromUserId());
            transaction.setToUserId(request.toUserId());
            transaction.setAmount(request.amount());
            transaction.setCreatedAt(LocalDateTime.now());

            transactionRepository.save(transaction);

            publishTransferCompletedEvent(request);
        } finally {
            redisLockService.unlock(request.fromUserId());
        }


    }

    private void publishTransferCompletedEvent(TransferRequest request) {

        TransferCompletedEvent event = new TransferCompletedEvent(
                request.fromUserId(),
                request.toUserId(),
                request.amount(),
                LocalDateTime.now()
        );

        kafkaProducerService.sendTransferCompletedEvent(event);
    }
}