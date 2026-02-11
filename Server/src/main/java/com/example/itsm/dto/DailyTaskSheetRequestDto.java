package com.example.itsm.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyTaskSheetRequestDto {

    @NotNull(message = "Task date is required")
    private LocalDate taskDate;

    @NotEmpty(message = "At least one task is required")
    @Valid
    private List<DailyTaskDto> tasks;

    private String comments;
}