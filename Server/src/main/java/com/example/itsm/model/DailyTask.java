package com.example.itsm.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

//import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long taskId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_sheet_id", nullable = false)
    private DailyTaskSheet taskSheet;

    @NotBlank(message = "Task description is required")
    @Column(name = "task_description", nullable = false, columnDefinition = "TEXT")
    private String taskDescription;

//    @NotNull(message = "Planned hours is required")
//    @DecimalMin(value = "0.5", message = "Planned hours must be at least 0.5")
//    @DecimalMax(value = "24.0", message = "Planned hours cannot exceed 24")
//    @Column(name = "planned_hours", nullable = false, precision = 4, scale = 2)
//    private BigDecimal plannedHours;
//
//    @DecimalMin(value = "0.0", message = "Actual hours cannot be negative")
//    @DecimalMax(value = "24.0", message = "Actual hours cannot exceed 24")
//    @Column(name = "actual_hours", precision = 4, scale = 2)
//    private BigDecimal actualHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TaskStatus status = TaskStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", length = 10)
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Min(value = 0, message = "Completion percentage cannot be less than 0")
    @Max(value = 100, message = "Completion percentage cannot exceed 100")
    @Column(name = "completion_percentage")
    private Integer completionPercentage = 0;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = TaskStatus.PENDING;
        }
        if (priority == null) {
            priority = TaskPriority.MEDIUM;
        }
        if (completionPercentage == null) {
            completionPercentage = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum TaskStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        BLOCKED
    }

    public enum TaskPriority {
        LOW,
        MEDIUM,
        HIGH,
        URGENT
    }
}