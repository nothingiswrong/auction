package com.auction.services.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class SellerDTO {
    private long id;
    private String name;
    private String avatarUrl;
}
