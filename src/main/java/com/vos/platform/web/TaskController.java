package com.vos.platform.web;

import com.vos.platform.common.enums.OperationType;
import com.vos.platform.service.TaskService;
import com.vos.platform.web.dto.LifecycleTaskRequest;
import com.vos.platform.web.dto.TaskResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/online")
    public TaskResponse createOnlineTask(@Valid @RequestBody LifecycleTaskRequest request) {
        return taskService.createLifecycleTask(OperationType.ONLINE, request);
    }

    @PostMapping("/offline")
    public TaskResponse createOfflineTask(@Valid @RequestBody LifecycleTaskRequest request) {
        return taskService.createLifecycleTask(OperationType.OFFLINE, request);
    }

    @GetMapping("/{taskId}")
    public TaskResponse getTask(@PathVariable Long taskId) {
        return taskService.getTask(taskId);
    }
}

