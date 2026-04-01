package com.example.wallet.service;
import com.example.wallet.exception.InsufficientFundsException;
import com.example.wallet.dto.WalletRequest;
import com.example.wallet.entity.Wallet;
import com.example.wallet.exception.NotFoundException;
import com.example.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository repository;

    public WalletService(WalletRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void update(WalletRequest req) {

        Wallet wallet = repository.findById(req.getWalletId())
                .orElseThrow(() -> new NotFoundException("Wallet not found"));

        if ("WITHDRAW".equalsIgnoreCase(req.getOperationType())) {

            if (wallet.getBalance() < req.getAmount()) {
                throw new InsufficientFundsException("Insufficient balance");
            }

            wallet.setBalance(wallet.getBalance() - req.getAmount());

        } else if ("DEPOSIT".equalsIgnoreCase(req.getOperationType())) {

            wallet.setBalance(wallet.getBalance() + req.getAmount());

        } else {
            throw new RuntimeException("Invalid operation type");
        }

        repository.save(wallet);
    }

    public Wallet getWallet(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Wallet not found"));
    }
}