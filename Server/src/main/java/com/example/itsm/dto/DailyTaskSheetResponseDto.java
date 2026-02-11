package com.example.itsm.dto;

import com.example.itsm.model.DailyTaskSheet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyTaskSheetResponseDto {

    private Long taskSheetId;
    private Long userId;
    private String userFullName;
    private String userEmail;
    private LocalDate taskDate;
    private DailyTaskSheet.TaskSheetStatus status;
    private BigDecimal totalHours;
    private String comments;
    private String managerComments;
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private Long approvedBy;
    private String approvedByName;
    private List<DailyTaskDto> tasks;
}