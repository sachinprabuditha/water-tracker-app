
package com.watertracker.h2go.service;

import com.watertracker.h2go.dto.DailyTotal;
import com.watertracker.h2go.model.WaterEntry;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HydrationCalculatorTest {

    private final ZoneId zoneId =
            ZoneId.of("Asia/Colombo");

    private final HydrationCalculator calculator =
            new HydrationCalculator(2000);


    // Helper method to create water entries
    private WaterEntry entry(int amount, LocalDate date) {

        return new WaterEntry(
                amount,
                date.atStartOfDay(zoneId).toInstant()
        );
    }


    // TEST 1: Total water consumed on a particular date
    @Test
    void shouldCalculateTotalWaterForDate() {

        LocalDate today = LocalDate.now(zoneId);

        List<WaterEntry> entries = List.of(
                entry(250, today),
                entry(500, today),
                entry(750, today),
                entry(1000, today.minusDays(1))
        );

        int actual = calculator.totalForDate(today, entries);

        assertEquals(1500, actual);
    }


    // TEST 2: Daily totals for the last 7 days
    @Test
    void shouldReturnDailyTotalsForLast7Days() {

        LocalDate today = LocalDate.now(zoneId);

        List<WaterEntry> entries = List.of(
                entry(500, today),
                entry(750, today.minusDays(2))
        );

        List<DailyTotal> result =
                calculator.dailyTotalsLast7Days(entries);

        // Should return exactly 7 days
        assertEquals(7, result.size());

        // First date should be 6 days ago
        assertEquals(today.minusDays(6),
                result.get(0).date());

        // Last date should be today
        assertEquals(today,
                result.get(6).date());

        // Today's total
        assertEquals(500,
                result.get(6).totalMl());

        // Two days ago
        assertEquals(750,
                result.get(4).totalMl());

        // Yesterday has no entries
        assertEquals(0,
                result.get(5).totalMl());
    }


    // TEST 3: Current streak of days meeting the goal
    @Test
    void shouldCalculateCurrentStreak() {

        LocalDate today = LocalDate.now(zoneId);

        List<WaterEntry> entries = List.of(
                entry(2000, today),
                entry(2200, today.minusDays(1)),
                entry(2500, today.minusDays(2)),
                entry(1500, today.minusDays(3))
        );

        int streak = calculator.currentStreak(entries);

        assertEquals(3, streak);
    }


    // TEST 4: Weekly average
    @Test
    void shouldCalculateWeeklyAverage() {

        LocalDate today = LocalDate.now(zoneId);

        List<WaterEntry> entries = List.of(
                entry(1000, today),
                entry(2000, today.minusDays(1))
        );

        double actual = calculator.weeklyAverage(entries);

        double expected = 3000.0 / 7;

        assertEquals(expected, actual, 0.001);
    }
}
