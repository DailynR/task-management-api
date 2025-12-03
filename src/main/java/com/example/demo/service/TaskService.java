package com.example.demo.service;

import com.example.demo.dto.TaskDTO;
import com.example.demo.exception.InvalidTaskStatusException;
import com.example.demo.exception.TaskNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class TaskService {

    // In-memory storage (would be a database in production)
    private final Map<Long, TaskDTO> tasks = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    private static final Set<String> VALID_STATUSES =
            Set.of("PENDING", "IN_PROGRESS", "COMPLETED");

    public List<TaskDTO> getAllTasks(String status, Integer minPriority) {
        List<TaskDTO> result = new ArrayList<>(tasks.values());

        if (status != null) {
            validateStatus(status);
            result = result.stream()
                    .filter(task -> task.getStatus().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        if (minPriority != null) {
            result = result.stream()
                    .filter(task -> task.getPriority() >= minPriority)
                    .collect(Collectors.toList());
        }

        return result;
    }

    public TaskDTO getTaskById(Long id) {
        TaskDTO task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    public TaskDTO createTask(TaskDTO taskDTO) {
        if (taskDTO.getStatus() != null) {
            validateStatus(taskDTO.getStatus());
        }

        if (taskDTO.getStatus() == null) {
            taskDTO.setStatus("PENDING");
        }
        if (taskDTO.getPriority() == null) {
            taskDTO.setPriority(1);
        }

        Long id = idCounter.getAndIncrement();
        taskDTO.setId(id);
        tasks.put(id, taskDTO);

        return taskDTO;
    }

    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        if (!tasks.containsKey(id)) {
            throw new TaskNotFoundException(id);
        }

        if (taskDTO.getStatus() != null) {
            validateStatus(taskDTO.getStatus());
        }

        taskDTO.setId(id);
        tasks.put(id, taskDTO);

        return taskDTO;
    }

    public TaskDTO updateTaskStatus(Long id, String newStatus) {
        TaskDTO task = getTaskById(id);
        validateStatus(newStatus);
        task.setStatus(newStatus.toUpperCase());
        return task;
    }

    public void deleteTask(Long id) {
        if (!tasks.containsKey(id)) {
            throw new TaskNotFoundException(id);
        }
        tasks.remove(id);
    }

    private void validateStatus(String status) {
        if (!VALID_STATUSES.contains(status.toUpperCase())) {
            throw new InvalidTaskStatusException(status);
        }
    }
}
