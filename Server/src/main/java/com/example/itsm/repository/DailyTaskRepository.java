package com.example.itsm.repository;

import com.example.itsm.model.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {

    List<DailyTask> findByTaskSheetTaskSheetId(Long taskSheetId);
}