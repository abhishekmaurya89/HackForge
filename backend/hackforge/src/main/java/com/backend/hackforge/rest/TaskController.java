package com.backend.hackforge.rest;
import com.backend.hackforge.dto.request.TaskRequest;
import com.backend.hackforge.dto.request.TaskStatusRequest;
import com.backend.hackforge.dto.response.TaskResponse;
import com.backend.hackforge.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/teams/{teamId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@PathVariable Long teamId, @Valid @RequestBody TaskRequest request, @AuthenticationPrincipal Long userId) {
        return taskService.createTask(teamId, request, userId);
    }

    @GetMapping("/teams/{teamId}/tasks")
    public List<TaskResponse> getTeamTasks(@PathVariable Long teamId, @AuthenticationPrincipal Long userId) {
        return taskService.getTeamTasks(teamId, userId);
    }
    @PutMapping("/tasks/{taskId}")
    public TaskResponse updateTask(@PathVariable Long taskId, @Valid @RequestBody TaskRequest request, @AuthenticationPrincipal Long userId) {
        return taskService.updateTask(taskId, request, userId);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public TaskResponse updateStatus(@PathVariable Long taskId, @Valid @RequestBody TaskStatusRequest request, @AuthenticationPrincipal Long userId) {
        return taskService.updateStatus(taskId, request, userId);
    }

    @DeleteMapping("/tasks/{taskId}")
    public void deleteTask(@PathVariable Long taskId, @AuthenticationPrincipal Long userId) {
        taskService.deleteTask(taskId, userId);
    }
}