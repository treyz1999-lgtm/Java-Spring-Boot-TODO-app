package com.ltd.task.task.dto;

import com.ltd.task.task.domain.TaskPriority;
import com.ltd.task.task.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateTaskRequest(
        @NotBlank String title,
        String description,
        @NotNull LocalDate dueDate,
        @NotNull TaskStatus status,
        @NotNull TaskPriority priority
) {
}
