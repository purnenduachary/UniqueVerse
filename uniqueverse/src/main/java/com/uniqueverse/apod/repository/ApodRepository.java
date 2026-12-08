
package com.uniqueverse.apod.repository;

import com.uniqueverse.apod.entity.ApodEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ApodRepository
        extends JpaRepository<ApodEntry, LocalDate> {

    Optional<ApodEntry> findTopByOrderByDateDesc();
}
