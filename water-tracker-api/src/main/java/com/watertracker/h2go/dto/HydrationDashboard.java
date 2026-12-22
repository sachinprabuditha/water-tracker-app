package com.watertracker.h2go.dto;

import java.util.List;

public record HydrationDashboard(
        int todayTotalMl,
        int dailyGoalMl,
        int remainingMl,
        int goalPercentage,
        int currentStreak,
        double weeklyAverageMl,
        List<DailyTotal> last7Days
) {}