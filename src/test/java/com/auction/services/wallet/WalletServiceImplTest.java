package com.auction.services.wallet;

import com.auction.exceptions.DuplicateException;
import com.auction.exceptions.NotFoundException;
import com.auction.models.wallet.ReservedSum;
import com.auction.models.wallet.Wallet;
import com.auction.repository.WalletRepository;
import com.auction.models.user.User;
import com.auction.services.wallet.exceptions.BalanceReservationException;
import com.auction.services.wallet.exceptions.InsufficientFundsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {
    @Mock
    WalletRepository walletRepository;

    Wallet wallet;

    @InjectMocks
    WalletServiceImpl walletService;

    public WalletServiceImplTest() {
        wallet = new Wallet();
        wallet.setId(1);
        wallet.setFreeBalance(BigDecimal.valueOf(100));
        wallet.setReservedBalance(new ArrayList<>());
        var u = new User();
        u.setId(1);
        wallet.setUser(u);
    }

    @BeforeEach
    void setUp() {
        when(walletRepository.findByUserIdWithLock(1)).thenReturn(Optional.of(wallet));
    }

    @Test
    void increaseBalanceSuccess() {
        walletService.increaseBalance(1, BigDecimal.valueOf(100.0));
        assertEquals(0, BigDecimal.valueOf(200).compareTo(wallet.getFreeBalance()));
    }

    @Test
    void withdrawBalanceSuccess() {
        walletService.withdrawBalance(1, BigDecimal.valueOf(55));
        assertEquals(0, BigDecimal.valueOf(45).compareTo(wallet.getFreeBalance()));
    }

    @Test
    void withdrawBalanceFailed_InsufficientFunds() {
        assertThrows(InsufficientFundsException.class, () -> walletService.withdrawBalance(1, BigDecimal.valueOf(155)));
    }

    @Test
    void reserveSumSuccess() {
        walletService.reserveSum(1, 1, BigDecimal.valueOf(100));
        assertTrue(wallet.getReservedBalance().stream().anyMatch(s -> s.getProductId() == 1));
    }

    @Test
    void reserveSumFailed_InsufficientFunds() {
        assertThrows(InsufficientFundsException.class, () -> walletService.reserveSum(1, 1, BigDecimal.valueOf(155)));
    }

    @Test
    void reserveSumFailed_DuplicateSum() {
        walletService.reserveSum(1, 1, BigDecimal.valueOf(20));
        assertThrows(DuplicateException.class, () -> walletService.reserveSum(1, 1, BigDecimal.valueOf(10)));
    }

    @Test
    void freeReservedSumSuccess() {
        wallet.getReservedBalance().add(new ReservedSum(1, BigDecimal.valueOf(33)));
        walletService.freeReservedSum(1, 1);
        assertFalse(wallet.getReservedBalance().stream().anyMatch(s -> s.getProductId() == 1));
    }

    @Test
    void freeReservedSumFailed_SumNotFound() {
        assertThrows(NotFoundException.class, () -> walletService.freeReservedSum(1, 44));
    }


    @Test
    void increaseReservedSumUntilNeededSumSuccess() {
        wallet.getReservedBalance().add(new ReservedSum(1, BigDecimal.valueOf(33)));
        walletService.increaseReservedSumUntilNeededSum(1, 1, BigDecimal.valueOf(66));
        assertEquals(0, wallet.getReservedBalance().stream()
                .filter(s -> s.getProductId() == 1)
                .findFirst()
                .get()
                .getSum().compareTo(BigDecimal.valueOf(66)));
    }

    @Test
    void increaseReservedSumUntilNeededSumFailed_SumAlreadyGreater() {
        wallet.getReservedBalance().add(new ReservedSum(1, BigDecimal.valueOf(33)));
        assertThrows(BalanceReservationException.class, () -> walletService.increaseReservedSumUntilNeededSum(1, 1, BigDecimal.valueOf(10)));
    }
}