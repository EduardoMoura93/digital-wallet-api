package com.fintech.wallet.dto.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferCompletedEvent(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        LocalDateTime occurredAt
) {}