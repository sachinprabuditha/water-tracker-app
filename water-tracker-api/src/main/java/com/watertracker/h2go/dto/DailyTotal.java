package com.watertracker.h2go.dto;

import java.time.LocalDate;

public record DailyTotal(
        LocalDate date,
        int totalMl
) {
}