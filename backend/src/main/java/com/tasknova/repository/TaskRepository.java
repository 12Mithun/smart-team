package com.tasknova.repository;

import com.tasknova.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssignedToId(Long userId);

    long countByStatus(String status);

    long countByAssignedToIdAndStatus(Long userId, String status);

}
