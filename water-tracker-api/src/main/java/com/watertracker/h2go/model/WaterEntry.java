package com.watertracker.h2go.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record WaterEntry(

        @Min(value = 50, message = "Minimum amount is 50 ml")
        @Max(value = 2000, message = "Maximum amount is 2000 ml")
        int amount,

        @NotNull(message = "Timestamp cannot be null")
        Instant timestamp

) {
}