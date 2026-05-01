package com.tasknova.service;

import com.tasknova.repository.ProjectRepository;
import com.tasknova.repository.TaskRepository;
import com.tasknova.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalTasks = taskRepository.count();
        long totalProjects = projectRepository.count();
        long totalUsers = userRepository.count();
        long completedTasks = taskRepository.countByStatus("DONE");
        long inProgressTasks = taskRepository.countByStatus("IN_PROGRESS");
        long todoTasks = taskRepository.countByStatus("TODO");

        stats.put("totalTasks", totalTasks);
        stats.put("totalProjects", totalProjects);
        stats.put("totalUsers", totalUsers);
        stats.put("completedTasks", completedTasks);
        stats.put("inProgressTasks", inProgressTasks);
        stats.put("todoTasks", todoTasks);

        // Completion percentage
        double completionRate = totalTasks > 0
                ? (completedTasks * 100.0) / totalTasks
                : 0.0;
        stats.put("completionRate", Math.round(completionRate));

        return stats;
    }

}
