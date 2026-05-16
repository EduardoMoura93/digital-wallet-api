package com.fintech.wallet.controller;

import com.fintech.wallet.domain.Wallet;
import com.fintech.wallet.repository.WalletRepository;
import com.fintech.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletRepository walletRepository;
    private final WalletService walletService;

    @PostMapping
    public Wallet create(@RequestBody Wallet wallet) {
        return walletRepository.save(wallet);
    }

    @GetMapping("/{userId}")
    public Wallet getByUserId(@PathVariable Long userId) {
        return walletService.getByUserId(userId);
    }
}
