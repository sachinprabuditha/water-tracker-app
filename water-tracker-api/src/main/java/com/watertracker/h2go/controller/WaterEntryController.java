package com.watertracker.h2go.controller;

import com.watertracker.h2go.dto.HydrationDashboard;
import com.watertracker.h2go.entity.WaterEntryEntity;
import com.watertracker.h2go.model.WaterEntry;
import com.watertracker.h2go.service.WaterEntryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/water-entries")
public class WaterEntryController {

    private final WaterEntryService waterEntryService;

    public WaterEntryController(WaterEntryService waterEntryService) {
        this.waterEntryService = waterEntryService;
    }

    // Create a water entry
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaterEntryEntity createEntry(
            @Valid @RequestBody WaterEntry entry
    ) {
        return waterEntryService.saveEntry(entry);
    }

    // Get all water entries
    @GetMapping
    public List<WaterEntryEntity> getAllEntries() {
        return waterEntryService.getAllEntries();
    }

    // Get one water entry by ID
    @GetMapping("/{id}")
    public WaterEntryEntity getEntryById(@PathVariable Long id) {
        return waterEntryService.getEntryById(id);
    }

    // Delete a water entry
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEntry(@PathVariable Long id) {
        waterEntryService.deleteEntry(id);
    }

    @GetMapping("/dashboard")
    public HydrationDashboard getDashboard() {
        return waterEntryService.getDashboard();
    }
}