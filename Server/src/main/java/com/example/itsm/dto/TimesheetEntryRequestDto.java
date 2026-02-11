package com.example.itsm.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimesheetEntryRequestDto {

    @NotNull(message = "Work date is required")
    private LocalDate workDate;

    @NotNull(message = "JIRA issue ID is required")
    private Long jiraIssueId;

    @NotNull(message = "Hours spent is required")
    @DecimalMin(value = "0.5", message = "Hours must be at least 0.5")
    @DecimalMax(value = "24.0", message = "Hours cannot exceed 24")
    private BigDecimal hoursSpent;

    @NotBlank(message = "Description is required")
    private String description;
}