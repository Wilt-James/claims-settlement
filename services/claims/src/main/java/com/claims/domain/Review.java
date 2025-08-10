package com.claims.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reviews")
@Data
@EqualsAndHashCode(callSuper = false)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false, unique = true)
    private Claim claim;

    @Column(nullable = false)
    private Boolean approved;

    @Column(length = 64)
    private String reviewer;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime ts;

    @Column(columnDefinition = "TEXT")
    private String notes;
}