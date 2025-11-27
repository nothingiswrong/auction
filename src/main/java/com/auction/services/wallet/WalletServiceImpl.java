package com.auction.services.wallet;

import com.auction.exceptions.DuplicateException;
import com.auction.exceptions.NotFoundException;
import com.auction.models.wallet.ReservedSum;
import com.auction.models.wallet.Wallet;
import com.auction.repository.WalletRepository;
import com.auction.services.wallet.exceptions.BalanceReservationException;
import com.auction.services.wallet.exceptions.InsufficientFundsException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
public class WalletServiceImpl implements WalletService {
    private WalletRepository walletRepository;

    @Override
    @Transactional
    public void increaseBalance(long userId, BigDecimal increaseSum) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        var currentBalance = wallet.getFreeBalance();
        wallet.setFreeBalance(currentBalance.add(increaseSum));
    }

    @Override
    @Transactional
    public void withdrawBalance(long userId, BigDecimal withdrawSum) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        assertSufficientBalance(wallet, withdrawSum);
        var currentBalance = wallet.getFreeBalance();
        wallet.setFreeBalance(currentBalance.subtract(withdrawSum));
    }

    @Override
    @Transactional
    public void reserveSum(long userId, long productId, BigDecimal sum) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        assertSufficientBalance(wallet, sum);
        var reservedSumExists = wallet.getReservedBalance().stream()
                .anyMatch(s -> s.getProductId() == productId);
        if (reservedSumExists) {
            throw new DuplicateException("Reserved sum already exists");
        }
        wallet.getReservedBalance().add(new ReservedSum(productId, sum));
        wallet.setFreeBalance(wallet.getFreeBalance().subtract(sum));
    }

    @Override
    @Transactional
    public void freeReservedSum(long userId, long productId) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        var reservedSum = wallet.getReservedBalance().stream()
                .filter(s -> s.getProductId() == productId)
                .findFirst()
                .orElseThrow(
                        () -> new NotFoundException("Reserved sum not found")
                );
        wallet.getReservedBalance().remove(reservedSum);
        wallet.setFreeBalance(wallet.getFreeBalance().add(reservedSum.getSum()));
    }

    @Override
    @Transactional
    public void increaseReservedSumUntilNeededSum(long userId, long productId, BigDecimal neededSum) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        var reservedSum = wallet.getReservedBalance().stream()
                .filter(s -> s.getProductId() == productId)
                .findFirst()
                .orElseThrow(
                        () -> new NotFoundException("Reserved sum not found")
                );
        if (reservedSum.getSum().compareTo(neededSum) >= 0) {
            throw new BalanceReservationException("Reserved sum already greater than needed sum or equal");
        }
        var remainingSum = neededSum.subtract(reservedSum.getSum());
        assertSufficientBalance(wallet, remainingSum);
        wallet.setFreeBalance(wallet.getFreeBalance().subtract(remainingSum));
        reservedSum.setSum(neededSum);
    }

    @Override
    public void increaseReservedSumUntilNeededSumOrCreate(long userId, long productId, BigDecimal sum) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        var reservedSum = wallet.getReservedBalance().stream()
                .filter(s -> s.getProductId() == productId)
                .findFirst();
        if (reservedSum.isPresent()) {
            increaseReservedSumUntilNeededSum(userId, productId, sum);
            return;
        }
        reserveSum(userId, productId, sum);
    }

    @Override
    @Transactional
    public void commitReservedSum(long userId, long productId) {
        var wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(
                () -> new NotFoundException("Wallet not found")
        );
        var reservedSum = wallet.getReservedBalance().stream()
                .filter(s -> s.getProductId() == productId)
                .findFirst()
                .orElseThrow(
                        () -> new NotFoundException("Reserved sum not found")
                );
        wallet.getReservedBalance().remove(reservedSum);
    }

    private void assertSufficientBalance(Wallet wallet, BigDecimal sum) {
        if (wallet.getFreeBalance().compareTo(sum) < 0) {
            throw new InsufficientFundsException(String.format("Wanted sum: %s, balance sum: %s", sum, wallet.getFreeBalance()));
        }
    }
}
