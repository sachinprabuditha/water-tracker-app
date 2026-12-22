
package com.watertracker.h2go.repository;

import com.watertracker.h2go.entity.WaterEntryEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WaterEntryRepository
        extends JpaRepository<WaterEntryEntity, Long> {

}
