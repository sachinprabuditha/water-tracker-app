
package com.watertracker.h2go.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "water_entries")
public class WaterEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int amount;

    @Column(nullable = false)
    private Instant timestamp;

    // Required by JPA
    protected WaterEntryEntity() {
    }

    public WaterEntryEntity(int amount, Instant timestamp) {
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public int getAmount() {
        return amount;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
