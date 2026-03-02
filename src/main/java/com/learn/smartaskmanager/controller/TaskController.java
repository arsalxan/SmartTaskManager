package com.learn.smartaskmanager.controller;

import com.learn.smartaskmanager.model.Priority;
import com.learn.smartaskmanager.model.Task;
import com.learn.smartaskmanager.model.TaskStatus;
import com.learn.smartaskmanager.service.TaskService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestParam String title, @RequestParam Priority priority) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(title, priority));
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<Void> assignTask(@PathVariable Long id, @RequestParam Long userId) {
        taskService.assignTask(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<Task>> getTasks(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        //too much if else update it later on not scalable voilates Open/Close Principle
        if (userId != null) {
            return ResponseEntity.ok(taskService.getTasksByUser(userId, pageable));
        } else if (status != null) {
            return ResponseEntity.ok(taskService.getTasksByStatus(status, pageable));
        } else if (priority != null) {
            return ResponseEntity.ok(taskService.getTasksByPriority(priority, pageable));
        } else {
            return ResponseEntity.ok(taskService.findAll(pageable));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) TaskStatus status) {
        return ResponseEntity.ok(taskService.updateTask(id, title, priority, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, @RequestParam Long requesterId) {
        taskService.softDeleteTask(id, requesterId);
        return ResponseEntity.noContent().build();
    }
}
