package com.example.itsm.dto;

import com.example.itsm.model.DailyTask;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyTaskDto {

    private Long taskId;

    @NotBlank(message = "Task description is required")
    private String taskDescription;

//    @NotNull(message = "Planned hours is required")
//    @DecimalMin(value = "0.5", message = "Planned hours must be at least 0.5")
//    @DecimalMax(value = "24.0", message = "Planned hours cannot exceed 24")
//    private BigDecimal plannedHours;
//
//    @DecimalMin(value = "0.0", message = "Actual hours cannot be negative")
//    @DecimalMax(value = "24.0", message = "Actual hours cannot exceed 24")
//    private BigDecimal actualHours;

    private DailyTask.TaskStatus status;
    private DailyTask.TaskPriority priority;

    @Min(value = 0, message = "Completion percentage cannot be less than 0")
    @Max(value = 100, message = "Completion percentage cannot exceed 100")
    private Integer completionPercentage;

    private String notes;
}