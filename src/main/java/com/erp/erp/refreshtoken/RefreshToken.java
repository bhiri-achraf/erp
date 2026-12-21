package com.erp.erp.refreshtoken;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "refresh_token")
@Getter

@Setter
@NoArgsConstructor
public class RefreshToken extends BaseUpdatedEntity {

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String tokenHash;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant revokedAt;

    private String userAgent;

    private String ip;

}
