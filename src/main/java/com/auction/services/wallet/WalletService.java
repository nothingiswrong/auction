package com.auction.services.wallet;

import java.math.BigDecimal;

public interface WalletService {
    void increaseBalance(long userId, BigDecimal increaseSum);

    void withdrawBalance(long userId, BigDecimal withdrawSum);

    void reserveSum(long userId, long productId, BigDecimal sum);

    void freeReservedSum(long userId, long productId);

    void increaseReservedSumUntilNeededSum(long userId, long productId, BigDecimal sum);

    void increaseReservedSumUntilNeededSumOrCreate(long userId, long productId, BigDecimal sum);

    void commitReservedSum(long userId, long productId);

}
