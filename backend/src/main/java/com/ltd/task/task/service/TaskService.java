package com.ltd.task.task.service;

import com.ltd.task.task.domain.Task;
import com.ltd.task.task.dto.CreateTaskRequest;
import com.ltd.task.task.dto.UpdateTaskRequest;
import com.ltd.task.task.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional
    public Task create(CreateTaskRequest request) {
        Task task = new Task(
                request.title(),
                request.description(),
                request.dueDate(),
                request.priority()
        );
        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    @Transactional
    public Task update(UUID taskId, UpdateTaskRequest request) {
        Task task = findById(taskId);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        return taskRepository.save(task);
    }

    @Transactional
    public void delete(UUID taskId) {
        Task task = findById(taskId);
        taskRepository.delete(task);
    }

    private Task findById(UUID taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found: " + taskId));
    }
}
