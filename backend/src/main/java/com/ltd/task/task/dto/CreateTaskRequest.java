package com.ltd.task.task.dto;

import com.ltd.task.task.domain.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateTaskRequest(
        @NotBlank String title,
        String description,
        @NotNull LocalDate dueDate,
        @NotNull TaskPriority priority
) {
}
