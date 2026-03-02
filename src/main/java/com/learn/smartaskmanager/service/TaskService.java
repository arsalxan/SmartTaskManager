package com.learn.smartaskmanager.service;

import com.learn.smartaskmanager.exception.InvalidOperationException;
import com.learn.smartaskmanager.exception.InvalidTaskException;
import com.learn.smartaskmanager.exception.TaskNotFoundException;
import com.learn.smartaskmanager.model.Priority;
import com.learn.smartaskmanager.model.Task;
import com.learn.smartaskmanager.model.TaskStatus;
import com.learn.smartaskmanager.model.User;
import com.learn.smartaskmanager.repository.TaskRepository;
import com.learn.smartaskmanager.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService implements GenericService<Task, Long> {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public Task createTask(String title, Priority priority) {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskException("Task title cannot be empty");
        }
        if (priority == null) {
            throw new InvalidTaskException("Priority cannot be null");
        }
        Task task = new Task(title, priority);
        return taskRepository.save(task);
    }

    @Override
    public Optional<Task> findById(Long taskId) {
        return taskRepository.findById(taskId).filter(task -> !task.isDeleted());
    }

    @Override
    public List<Task> findAll(Pageable pageable) {
        return taskRepository.findByDeletedFalse(pageable);
    }

    @Override
    public void deleteById(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .filter(t -> !t.isDeleted())
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + taskId));
        task.setDeleted(true);
        taskRepository.save(task);
    }
    public Task updateTask(Long taskId, String title, Priority priority, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .filter(t -> !t.isDeleted())
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + taskId));

        if (title != null && !title.trim().isEmpty()) {
            task.setTitle(title);
        }
        if (priority != null) {
            task.setPriority(priority);
        }
        if (status != null) {
            task.setStatus(status);
        }

        return taskRepository.save(task);
    }

    public void softDeleteTask(Long taskId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidOperationException("User not found"));

        if (!user.isAdmin()) {
            throw new InvalidOperationException("Only Admin users can delete tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        task.setDeleted(true);
        taskRepository.save(task);
    }

    public void assignTask(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .filter(t -> !t.isDeleted())
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidOperationException("User not found"));

        task.setAssignedUser(user);
        taskRepository.save(task);
    }

    public List<Task> getTasksByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidOperationException("User not found"));
        return taskRepository.findByAssignedUserAndDeletedFalse(user, pageable);
    }

    public List<Task> getTasksByStatus(TaskStatus status, Pageable pageable) {
        return taskRepository.findByStatusAndDeletedFalse(status, pageable);
    }

    public List<Task> getTasksByPriority(Priority priority, Pageable pageable) {
        return taskRepository.findByPriorityAndDeletedFalse(priority, pageable);
    }
}
