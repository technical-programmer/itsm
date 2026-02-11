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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_task_sheets",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "task_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyTaskSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_sheet_id")
    private Long taskSheetId;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull(message = "Task date is required")
    @Column(name = "task_date", nullable = false)
    private LocalDate taskDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TaskSheetStatus status = TaskSheetStatus.DRAFT;

    @Column(name = "total_hours", precision = 5, scale = 2)
    private BigDecimal totalHours;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "manager_comments", columnDefinition = "TEXT")
    private String managerComments;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by")
    private Long approvedBy;

    @OneToMany(mappedBy = "taskSheet", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DailyTask> tasks = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = TaskSheetStatus.DRAFT;
        }
    }

    public enum TaskSheetStatus {
        DRAFT,
        SUBMITTED,
        APPROVED,
        REJECTED
    }
}