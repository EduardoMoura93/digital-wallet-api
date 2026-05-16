package com.fintech.wallet.controller;

import com.fintech.wallet.request.TransferRequest;
import com.fintech.wallet.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransferService transferService;

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferRequest request) {
        transferService.transfer(request);
        return "Transfer completed successfully";
    }
}
