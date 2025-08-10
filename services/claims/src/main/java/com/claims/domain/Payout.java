package com.claims.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payouts")
@Data
@EqualsAndHashCode(callSuper = false)
public class Payout {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false, unique = true)
    private Claim claim;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentStatus status;

    @Column(name = "transfer_ref", length = 128)
    private String transferRef;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime ts;

    public enum PaymentMethod {
        BANK_TRANSFER, THIRD_PARTY
    }

    public enum PaymentStatus {
        PENDING, PROCESSING, SUCCESS, FAILED
    }
}