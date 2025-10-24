package com.auction.models.order;

public enum OrderStage {
    WAITING_FOR_PAYMENT,
    ON_THE_WAY,
    GOT,
    CANCELLING,
    CANCELED
}
