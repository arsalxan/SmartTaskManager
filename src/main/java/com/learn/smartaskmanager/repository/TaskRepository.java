package com.learn.smartaskmanager.repository;

import com.learn.smartaskmanager.model.Task;
import com.learn.smartaskmanager.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.learn.smartaskmanager.model.TaskStatus;
import com.learn.smartaskmanager.model.Priority;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByDeletedFalse(Pageable pageable);

    List<Task> findByAssignedUserAndDeletedFalse(User user, Pageable pageable);

    List<Task> findByStatusAndDeletedFalse(TaskStatus status, Pageable pageable);

    List<Task> findByPriorityAndDeletedFalse(Priority priority, Pageable pageable);
}
