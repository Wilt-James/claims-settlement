package com.claims.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "claim_events")
@Data
@EqualsAndHashCode(callSuper = false)
@Slf4j
public class ClaimEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;

    @Column(name = "payload", columnDefinition = "TEXT")
    private String payloadJson;

    @Column(length = 64)
    private String operator;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime ts;

    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Transient
    private Map<String, Object> payload;

    public Map<String, Object> getPayload() {
        if (payload == null && payloadJson != null) {
            try {
                payload = objectMapper.readValue(payloadJson, new TypeReference<Map<String, Object>>() {});
            } catch (JsonProcessingException e) {
                log.warn("Failed to parse payload JSON: {}", payloadJson, e);
                payload = new HashMap<>();
            }
        }
        return payload != null ? payload : new HashMap<>();
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
        if (payload != null) {
            try {
                this.payloadJson = objectMapper.writeValueAsString(payload);
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize payload to JSON: {}", payload, e);
                this.payloadJson = "{}";
            }
        } else {
            this.payloadJson = null;
        }
    }
}