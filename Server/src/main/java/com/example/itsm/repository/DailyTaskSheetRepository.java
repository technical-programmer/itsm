package com.example.itsm.repository;

import com.example.itsm.model.DailyTaskSheet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyTaskSheetRepository extends JpaRepository<DailyTaskSheet, Long> {

    List<DailyTaskSheet> findByUserId(Long userId);

    List<DailyTaskSheet> findByUserIdAndStatus(Long userId, DailyTaskSheet.TaskSheetStatus status);

    Optional<DailyTaskSheet> findByUserIdAndTaskDate(Long userId, LocalDate taskDate);

    List<DailyTaskSheet> findByTaskDateBetween(LocalDate startDate, LocalDate endDate);

    List<DailyTaskSheet> findByStatus(DailyTaskSheet.TaskSheetStatus status);

    boolean existsByUserIdAndTaskDate(Long userId, LocalDate taskDate);
}