package com.taskmanager.taskmanager.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanager.taskmanager.dto.TaskDashboardResponse;
import com.taskmanager.taskmanager.dto.TaskRequest;
import com.taskmanager.taskmanager.dto.TaskResponse;
import com.taskmanager.taskmanager.dto.TaskStatusRequest;
import com.taskmanager.taskmanager.service.TaskService;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponse> createTask(@RequestBody TaskRequest request, Authentication authentication) {
        return ResponseEntity.ok(taskService.createTask(request, authentication));
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            Authentication authentication) {
        if (keyword != null || status != null || priority != null) {
            return ResponseEntity.ok(taskService.searchTasks(keyword, status, priority, authentication));
        }
        return ResponseEntity.ok(taskService.getAllTasks(authentication));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(taskService.getTaskById(id, authentication));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
            @RequestBody TaskRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(taskService.updateTask(id, request, authentication));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, Authentication authentication) {
        taskService.deleteTask(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/tasks/{id}/status")
    public ResponseEntity<TaskResponse> changeTaskStatus(@PathVariable Long id,
            @RequestBody TaskStatusRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(taskService.changeTaskStatus(id, request, authentication));
    }

    @PatchMapping("/tasks/{id}/priority")
    public ResponseEntity<TaskResponse> changeTaskPriority(@PathVariable Long id,
            @RequestBody TaskStatusRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(taskService.changeTaskPriority(id, request.getStatus(), authentication));
    }

    @GetMapping("/tasks/dashboard")
    public ResponseEntity<TaskDashboardResponse> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(taskService.getDashboard(authentication));
    }
}