package com.fintech.wallet.service;

import com.fintech.wallet.domain.Wallet;
import com.fintech.wallet.repository.TransactionRepository;
import com.fintech.wallet.repository.WalletRepository;
import com.fintech.wallet.request.TransferRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private RedisLockService redisLockService;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @Mock
    private StringRedisTemplate redisTemplate;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldThrowExceptionWhenBalanceIsInsufficient() {
        TransferRequest request = new TransferRequest(
                1L,
                2L,
                new BigDecimal("500.00")
        );

        Wallet sender = new Wallet();
        sender.setUserId(1L);
        sender.setBalance(new BigDecimal("100.00"));

        Wallet receiver = new Wallet();
        receiver.setUserId(2L);
        receiver.setBalance(new BigDecimal("50.00"));

        when(redisLockService.lock(1L)).thenReturn(true);
        when(walletRepository.findByUserId(1L)).thenReturn(Optional.of(sender));
        when(walletRepository.findByUserId(2L)).thenReturn(Optional.of(receiver));

        assertThrows(RuntimeException.class, () -> transferService.transfer(request));

        verify(transactionRepository, never()).save(any());
        verify(kafkaProducerService, never()).sendTransferCompletedEvent(any());
        verify(redisLockService).unlock(1L);
    }
}