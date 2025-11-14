package com.auction.models.order;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStageTimeStampId implements Serializable {

    private Long orderId;

    @Enumerated(EnumType.STRING)
    private OrderStage orderStage;
}