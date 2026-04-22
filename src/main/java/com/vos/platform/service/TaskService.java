package com.vos.platform.service;

import com.vos.platform.common.enums.OperationType;
import com.vos.platform.common.enums.OutboxStatus;
import com.vos.platform.common.enums.RoutingStatus;
import com.vos.platform.common.enums.TaskStatus;
import com.vos.platform.domain.*;
import com.vos.platform.repository.*;
import com.vos.platform.web.dto.LifecycleTaskRequest;
import com.vos.platform.web.dto.TaskResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final PlatformTaskRepository platformTaskRepository;
    private final TaskDetailRepository taskDetailRepository;
    private final PhoneNumberRepository phoneNumberRepository;
    private final GatewayRepository gatewayRepository;
    private final PhoneNumberGatewayRoutingRepository routingRepository;
    private final EventOutboxRepository eventOutboxRepository;
    private final RoutingProjectionService routingProjectionService;

    @Transactional
    public TaskResponse createLifecycleTask(OperationType operationType, LifecycleTaskRequest request) {
        PlatformTask task = new PlatformTask();
        task.setType(operationType);
        task.setStatus(TaskStatus.RUNNING);
        task.setCreateBy(request.operator());
        task.setTotalCount(request.phoneNumbers().size());
        platformTaskRepository.save(task);

        Gateway gateway = gatewayRepository.findByName(request.gatewayName()).orElseGet(Gateway::new);
        gateway.setName(request.gatewayName());
        gateway.setLineProviderName(request.lineProviderName());
        gateway.setTenantShortName(request.tenantShortName());
        gateway.setRemoteIp(request.remoteIp());
        gatewayRepository.save(gateway);

        for (String phoneValue : request.phoneNumbers()) {
            TaskDetail detail = new TaskDetail();
            detail.setTaskId(task.getId());
            detail.setBusinessKey(phoneValue);
            detail.setKeyType("PHONE_NUMBER");
            detail.setTaskInfo(operationType.name() + " -> " + request.gatewayName());

            PhoneNumber phoneNumber = phoneNumberRepository.findByPhoneNumber(phoneValue).orElse(null);
            if (phoneNumber == null) {
                detail.setStatus(TaskStatus.FAILED);
                detail.setFailReason("PHONE_NUMBER_NOT_FOUND");
                task.setFailCount(task.getFailCount() + 1);
                taskDetailRepository.save(detail);
                continue;
            }

            RoutingStatus routingStatus = operationType == OperationType.ONLINE ? RoutingStatus.ONLINE : RoutingStatus.OFFLINE;
            PhoneNumberGatewayRouting routing = routingRepository.findByPhoneIdAndGatewayName(phoneNumber.getId(), gateway.getName())
                    .orElseGet(PhoneNumberGatewayRouting::new);
            routing.setPhoneId(phoneNumber.getId());
            routing.setGatewayName(gateway.getName());
            routing.setStatus(routingStatus);
            routingRepository.save(routing);

            phoneNumber.setStatus(routingStatus);
            phoneNumberRepository.save(phoneNumber);

            EventOutbox outbox = new EventOutbox();
            outbox.setEventId(UUID.randomUUID().toString());
            outbox.setEventType(operationType == OperationType.ONLINE ? "PHONE_NUMBER_ONLINE" : "PHONE_NUMBER_OFFLINE");
            outbox.setAggregateType("PHONE_NUMBER_ROUTING");
            outbox.setAggregateId(String.valueOf(phoneNumber.getId()));
            outbox.setPayload("""
                    {"phoneNumber":"%s","gatewayName":"%s","lineProviderName":"%s","status":"%s","occurredAt":"%s"}
                    """.formatted(phoneValue, gateway.getName(), gateway.getLineProviderName(), routingStatus.name(), LocalDateTime.now()));
            outbox.setStatus(OutboxStatus.SENT);
            outbox.setSentAt(LocalDateTime.now());
            eventOutboxRepository.save(outbox);
            routingProjectionService.apply(outbox, phoneValue, gateway.getName(), gateway.getLineProviderName(), routingStatus.name());

            detail.setStatus(TaskStatus.SUCCESS);
            task.setSuccessCount(task.getSuccessCount() + 1);
            taskDetailRepository.save(detail);
        }

        if (task.getFailCount() == 0) {
            task.setStatus(TaskStatus.SUCCESS);
        } else if (task.getSuccessCount() > 0) {
            task.setStatus(TaskStatus.PARTIAL_SUCCESS);
        } else {
            task.setStatus(TaskStatus.FAILED);
        }
        platformTaskRepository.save(task);
        return getTask(task.getId());
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long taskId) {
        PlatformTask task = platformTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("TASK_NOT_FOUND"));
        List<TaskResponse.TaskDetailResponse> details = taskDetailRepository.findByTaskId(taskId).stream()
                .map(detail -> new TaskResponse.TaskDetailResponse(
                        detail.getBusinessKey(),
                        detail.getStatus(),
                        detail.getFailReason()))
                .toList();
        return new TaskResponse(
                task.getId(),
                task.getType().name(),
                task.getStatus(),
                task.getTotalCount(),
                task.getSuccessCount(),
                task.getFailCount(),
                details
        );
    }
}

