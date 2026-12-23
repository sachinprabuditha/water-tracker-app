
package com.watertracker.h2go.service;

import com.watertracker.h2go.dto.DailyTotal;
import com.watertracker.h2go.model.WaterEntry;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class HydrationCalculator {

    private final int dailyGoalMl;
    private final ZoneId zoneId;

    public HydrationCalculator(
            @Value("${app.hydration.daily-goal-ml:2000}") int dailyGoalMl
    ) {
        this.dailyGoalMl = dailyGoalMl;
        this.zoneId = ZoneId.of("Asia/Colombo");
    }

    // 1. Calculate total water consumed on a specific date
    public int totalForDate(
            LocalDate date,
            List<WaterEntry> entries
    ) {
        return entries.stream()
                .filter(entry -> entry.timestamp()
                        .atZone(zoneId)
                        .toLocalDate()
                        .equals(date))
                .mapToInt(WaterEntry::amount)
                .sum();
    }

    // 2. Calculate daily totals for the last 7 days
    public List<DailyTotal> dailyTotalsLast7Days(
            List<WaterEntry> entries
    ) {
        LocalDate today = LocalDate.now(zoneId);

        return IntStream.range(0, 7)
                .mapToObj(i -> today.minusDays(6 - i))
                .map(date -> new DailyTotal(
                        date,
                        totalForDate(date, entries)
                ))
                .toList();
    }

    // 3. Calculate current streak of days meeting the goal
    public int currentStreak(
            List<WaterEntry> entries
    ) {
        LocalDate date = LocalDate.now(zoneId);
        int streak = 0;

        while (totalForDate(date, entries) >= dailyGoalMl) {
            streak++;
            date = date.minusDays(1);
        }

        return streak;
    }

    // 4. Calculate weekly average
    public double weeklyAverage(
            List<WaterEntry> entries
    ) {
        int total = dailyTotalsLast7Days(entries)
                .stream()
                .mapToInt(DailyTotal::totalMl)
                .sum();

        return total / 7.0;
    }

    // 5. Retrieve the configured daily goal
    public int getDailyGoalMl() {
        return dailyGoalMl;
    }
}
