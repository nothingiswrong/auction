package com.auction.models.user;

import com.auction.models.product.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    private long id;

    private String name;

    private UserRole role;

    private String profileImageUrl;

    @Column(nullable = false, unique = true)
    private String email;

    private String passwordHash;


    @ManyToMany
    @JoinTable(
        name = "cart_products",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> cartProducts;
}
