package com.example.itsm.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "weekly_timesheets",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "week_start_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeeklyTimesheet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "timesheet_id")
    private Long timesheetId;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull(message = "Week start date is required")
    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @NotNull(message = "Week end date is required")
    @Column(name = "week_end_date", nullable = false)
    private LocalDate weekEndDate;

    @NotNull(message = "Total hours is required")
    @Column(name = "total_hours", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private WeeklyTimesheetStatus status = WeeklyTimesheetStatus.DRAFT;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by")
    private Long approvedBy;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = WeeklyTimesheetStatus.DRAFT;
        }
    }

    public enum WeeklyTimesheetStatus {
        DRAFT,
        SUBMITTED,
        APPROVED,
        REJECTED
    }
}