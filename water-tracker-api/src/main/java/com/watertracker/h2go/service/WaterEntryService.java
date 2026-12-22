package com.watertracker.h2go.service;

import com.watertracker.h2go.dto.DailyTotal;
import com.watertracker.h2go.entity.WaterEntryEntity;
import com.watertracker.h2go.model.WaterEntry;
import com.watertracker.h2go.repository.WaterEntryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import com.watertracker.h2go.dto.HydrationDashboard;
import java.time.ZoneId;

@Service
@Transactional
public class WaterEntryService {

    private final WaterEntryRepository repository;
    private final HydrationCalculator calculator;

    public WaterEntryService(
            WaterEntryRepository repository,
            HydrationCalculator calculator
    ) {
        this.repository = repository;
        this.calculator = calculator;
    }

    // 1. Save a water entry
    public WaterEntryEntity saveEntry(WaterEntry entry) {

        WaterEntryEntity entity = new WaterEntryEntity(
                entry.amount(),
                entry.timestamp()
        );

        return repository.save(entity);
    }

    // 2. Retrieve all water entries
    @Transactional(readOnly = true)
    public List<WaterEntryEntity> getAllEntries() {
        return repository.findAll();
    }

    // 3. Retrieve one entry by ID
    @Transactional(readOnly = true)
    public WaterEntryEntity getEntryById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Water entry not found with ID: " + id
                        )
                );
    }

    // 4. Delete a water entry
    public void deleteEntry(Long id) {

        if (!repository.existsById(id)) {
            throw new NoSuchElementException(
                    "Water entry not found with ID: " + id
            );
        }

        repository.deleteById(id);
    }

    // 5. Convert database entities into model records
    @Transactional(readOnly = true)
    protected List<WaterEntry> getWaterEntryModels() {

        return repository.findAll()
                .stream()
                .map(entity -> new WaterEntry(
                        entity.getAmount(),
                        entity.getTimestamp()
                ))
                .toList();
    }

    // 6. Calculate total water for a date
    @Transactional(readOnly = true)
    public int getTotalForDate(LocalDate date) {
        return calculator.totalForDate(
                date,
                getWaterEntryModels()
        );
    }

    // 7. Get daily totals for the last seven days
    @Transactional(readOnly = true)
    public List<DailyTotal> getLast7DaysTotals() {
        return calculator.dailyTotalsLast7Days(
                getWaterEntryModels()
        );
    }

    // 8. Get current hydration streak
    @Transactional(readOnly = true)
    public int getCurrentStreak() {
        return calculator.currentStreak(
                getWaterEntryModels()
        );
    }

    // 9. Get weekly average
    @Transactional(readOnly = true)
    public double getWeeklyAverage() {
        return calculator.weeklyAverage(
                getWaterEntryModels()
        );
    }

    @Transactional(readOnly = true)
    public HydrationDashboard getDashboard() {

        List<WaterEntry> entries = getWaterEntryModels();

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Colombo"));

        int todayTotal = calculator.totalForDate(today, entries);
        int dailyGoal = calculator.getDailyGoalMl();

        int remaining = Math.max(0, dailyGoal - todayTotal);

        int percentage = dailyGoal > 0
                ? (int) Math.round((todayTotal * 100.0) / dailyGoal)
                : 0;

        return new HydrationDashboard(
                todayTotal,
                dailyGoal,
                remaining,
                percentage,
                calculator.currentStreak(entries),
                calculator.weeklyAverage(entries),
                calculator.dailyTotalsLast7Days(entries)
        );
    }
}