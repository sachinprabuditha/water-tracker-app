package com.watertracker.h2go.controller;

import com.watertracker.h2go.entity.WaterEntryEntity;
import com.watertracker.h2go.repository.WaterEntryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:watertracker-test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.h2.console.enabled=false",
        "app.hydration.daily-goal-ml=2000"
})
@AutoConfigureMockMvc
class WaterEntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WaterEntryRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    // 1. Test creating a water entry
    @Test
    void shouldCreateWaterEntry() throws Exception {

        String requestBody = """
                {
                    "amount": 250,
                    "timestamp": "2026-12-23T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/water-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.amount").value(250));
    }

    // 2. Test retrieving all entries
    @Test
    void shouldGetAllWaterEntries() throws Exception {

        repository.save(new WaterEntryEntity(
                250, Instant.parse("2026-12-23T10:00:00Z")
        ));

        repository.save(new WaterEntryEntity(
                500, Instant.parse("2026-12-23T11:00:00Z")
        ));

        mockMvc.perform(get("/api/water-entries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // 3. Test retrieving an entry by ID
    @Test
    void shouldGetWaterEntryById() throws Exception {

        WaterEntryEntity saved = repository.save(
                new WaterEntryEntity(
                        250,
                        Instant.parse("2026-12-23T10:00:00Z")
                )
        );

        mockMvc.perform(get("/api/water-entries/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(250));
    }

    // 4. Test deleting an entry
    @Test
    void shouldDeleteWaterEntry() throws Exception {

        WaterEntryEntity saved = repository.save(
                new WaterEntryEntity(
                        250,
                        Instant.parse("2026-12-23T10:00:00Z")
                )
        );

        mockMvc.perform(delete(
                        "/api/water-entries/" + saved.getId()
                ))
                .andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions.assertFalse(
                repository.existsById(saved.getId())
        );
    }

    // 5. Test invalid water amount
    @Test
    void shouldRejectInvalidWaterAmount() throws Exception {

        String requestBody = """
                {
                    "amount": 25,
                    "timestamp": "2026-12-23T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/water-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // 6. Test hydration dashboard
    @Test
    void shouldGetHydrationDashboard() throws Exception {

        repository.save(new WaterEntryEntity(
                250,
                Instant.now()
        ));

        mockMvc.perform(get("/api/water-entries/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todayTotalMl").value(250))
                .andExpect(jsonPath("$.dailyGoalMl").value(2000))
                .andExpect(jsonPath("$.remainingMl").value(1750))
                .andExpect(jsonPath("$.last7Days.length()").value(7));
    }
}