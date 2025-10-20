package com.auction.services.auth;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import com.auction.models.user.User;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefreshTokenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true)
    private String token;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private long expiresAt; //unix time stamp
}
