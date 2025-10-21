package com.auction.repository;

import com.auction.services.auth.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    Optional<RefreshTokenEntity> findByToken(String token);

    @Modifying
    @Query("UPDATE RefreshTokenEntity r SET r.token = :newToken, r.expiresAt = :expiryDate " +
            "WHERE r.user.id = :userId")
    int updateTokenByUserId(@Param("userId") Long userId,
                            @Param("newToken") String newToken,
                            @Param("expiryDate") long expiryDate);
}
