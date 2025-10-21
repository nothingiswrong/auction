package com.auction.models.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.auction.models.user.User;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @Id
    private long id;

    private String name;

    private String description;

    private BigDecimal price;

    @ElementCollection
    @CollectionTable(
            name = "image_urls",
            joinColumns = @JoinColumn(name = "image_id")
    )
    @Column(name = "image_url")
    private List<String> imageUrls;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="seller_id")
    private User seller;

    @Enumerated(EnumType.STRING)
    private ProductQuality quality;

    @Enumerated(EnumType.STRING)
    private SaleStatus saleStatus;
}
