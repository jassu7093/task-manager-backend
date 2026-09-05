package com.taskmanager.taskmanager.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.taskmanager.taskmanager.dto.TaskDashboardResponse;
import com.taskmanager.taskmanager.dto.TaskRequest;
import com.taskmanager.taskmanager.dto.TaskResponse;
import com.taskmanager.taskmanager.dto.TaskStatusRequest;
import com.taskmanager.taskmanager.model.Task;
import com.taskmanager.taskmanager.model.User;
import com.taskmanager.taskmanager.repository.TaskRepository;
import com.taskmanager.taskmanager.repository.UserRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskRequest request, Authentication authentication) {
        String title = normalizeTitle(request.getTitle());
        User user = getCurrentUser(authentication);

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(request.getDescription());
        task.setDueDate(parseDueDate(request.getDueDate()));
        task.setPriority(parsePriority(request.getPriority(), true));
        task.setStatus(parseStatus(request.getStatus(), true));
        task.setUser(user);

        return TaskResponse.from(taskRepository.save(task));
    }

    public List<TaskResponse> getAllTasks(Authentication authentication) {
        Long userId = getCurrentUser(authentication).getId();
        return taskRepository.findAllByUserId(userId).stream()
                .map(TaskResponse::from)
                .toList();
    }

    public List<TaskResponse> searchTasks(String keyword, String status, String priority, Authentication authentication) {
        Long userId = getCurrentUser(authentication).getId();
        List<Task> tasks = taskRepository.findAllByUserId(userId);

        return tasks.stream()
                .filter(task -> keyword == null || keyword.isBlank()
                        || task.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || (task.getDescription() != null && task.getDescription().toLowerCase().contains(keyword.toLowerCase())))
                .filter(task -> status == null || status.isBlank() || task.getStatus().name().equalsIgnoreCase(status))
                .filter(task -> priority == null || priority.isBlank() || task.getPriority().name().equalsIgnoreCase(priority))
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse getTaskById(Long id, Authentication authentication) {
        Task task = taskRepository.findByIdAndUserId(id, getCurrentUser(authentication).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        return TaskResponse.from(task);
    }

    public TaskResponse updateTask(Long id, TaskRequest request, Authentication authentication) {
        Task task = taskRepository.findByIdAndUserId(id, getCurrentUser(authentication).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            task.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getPriority() != null) {
            task.setPriority(parsePriority(request.getPriority(), false));
        }
        if (request.getStatus() != null) {
            task.setStatus(parseStatus(request.getStatus(), false));
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    public void deleteTask(Long id, Authentication authentication) {
        Task task = taskRepository.findByIdAndUserId(id, getCurrentUser(authentication).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        taskRepository.delete(task);
    }

    public TaskResponse changeTaskStatus(Long id, TaskStatusRequest request, Authentication authentication) {
        Task task = taskRepository.findByIdAndUserId(id, getCurrentUser(authentication).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        task.setStatus(parseStatus(request.getStatus(), false));
        return TaskResponse.from(taskRepository.save(task));
    }

    public TaskResponse changeTaskPriority(Long id, String priority, Authentication authentication) {
        Task task = taskRepository.findByIdAndUserId(id, getCurrentUser(authentication).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        task.setPriority(parsePriority(priority, false));
        return TaskResponse.from(taskRepository.save(task));
    }

    public TaskDashboardResponse getDashboard(Authentication authentication) {
        Long userId = getCurrentUser(authentication).getId();
        List<Task> tasks = taskRepository.findAllByUserId(userId);

        long total = tasks.size();
        long todo = tasks.stream().filter(task -> task.getStatus() == Task.Status.TODO).count();
        long inProgress = tasks.stream().filter(task -> task.getStatus() == Task.Status.IN_PROGRESS).count();
        long done = tasks.stream().filter(task -> task.getStatus() == Task.Status.DONE).count();
        long highPriority = tasks.stream().filter(task -> task.getPriority() == Task.Priority.HIGH).count();

        return new TaskDashboardResponse(total, todo, inProgress, done, highPriority);
    }

    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
    }

    private String normalizeTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task title is required");
        }
        return title.trim();
    }

    private LocalDate parseDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            return LocalDate.now().plusDays(7);
        }
        return dueDate;
    }

    private Task.Status parseStatus(String statusValue, boolean required) {
        if (statusValue == null || statusValue.isBlank()) {
            if (required) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task status is required");
            }
            return Task.Status.TODO;
        }

        try {
            return Task.Status.valueOf(statusValue.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed values: TODO, IN_PROGRESS, DONE");
        }
    }

    private Task.Priority parsePriority(String priorityValue, boolean required) {
        if (priorityValue == null || priorityValue.isBlank()) {
            if (required) {
                return Task.Priority.MEDIUM;
            }
            return Task.Priority.MEDIUM;
        }

        try {
            return Task.Priority.valueOf(priorityValue.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid priority. Allowed values: LOW, MEDIUM, HIGH");
        }
    }
}