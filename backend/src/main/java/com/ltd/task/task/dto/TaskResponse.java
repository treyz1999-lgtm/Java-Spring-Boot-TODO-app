package com.ltd.task.task.dto;

import com.ltd.task.task.domain.Task;
import com.ltd.task.task.domain.TaskPriority;
import com.ltd.task.task.domain.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        String title,
        String description,
        LocalDate dueDate,
        TaskStatus status,
        TaskPriority priority,
        Instant created,
        Instant updated
) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus(),
                task.getPriority(),
                task.getCreated(),
                task.getUpdated()
        );
    }
}
