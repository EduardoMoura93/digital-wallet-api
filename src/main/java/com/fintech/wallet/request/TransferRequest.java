package com.fintech.wallet.request;

import java.math.BigDecimal;

public record TransferRequest(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount
) {}