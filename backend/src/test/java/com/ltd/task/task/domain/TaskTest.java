package com.ltd.task.task.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TaskTest {

    @Test
    void exposesExpectedEnumValues() {
        assertArrayEquals(
                new TaskStatus[]{TaskStatus.OPEN, TaskStatus.COMPLETE},
                TaskStatus.values()
        );
        assertArrayEquals(
                new TaskPriority[]{TaskPriority.HIGH, TaskPriority.MEDIUM, TaskPriority.LOW},
                TaskPriority.values()
        );
    }

    @Test
    void defaultsNewTasksToOpen() {
        Task task = new Task("Walk the dog", "Rex needs a walk",
                LocalDate.of(2026, 7, 28), TaskPriority.HIGH);

        assertEquals(TaskStatus.OPEN, task.getStatus());
    }

    @Test
    void initializesAndUpdatesLifecycleTimestamps() {
        Task task = new Task("Walk the dog", null,
                LocalDate.of(2026, 7, 28), TaskPriority.HIGH);

        task.onCreate();

        Instant created = task.getCreated();
        Instant initialUpdated = task.getUpdated();
        assertNotNull(created);
        assertEquals(created, initialUpdated);

        task.onUpdate();

        assertEquals(created, task.getCreated());
        assertFalse(task.getUpdated().isBefore(initialUpdated));
    }
}
