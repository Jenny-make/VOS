package com.vos.platform.service;

import com.vos.platform.common.enums.CallOrderStatus;
import com.vos.platform.common.enums.OperationType;
import com.vos.platform.common.enums.TaskStatus;
import com.vos.platform.common.enums.WorkOrderStatus;
import com.vos.platform.domain.CallOrder;
import com.vos.platform.domain.PhoneNumber;
import com.vos.platform.domain.PlatformTask;
import com.vos.platform.domain.WorkOrder;
import com.vos.platform.repository.CallOrderRepository;
import com.vos.platform.repository.PhoneNumberRepository;
import com.vos.platform.repository.PlatformTaskRepository;
import com.vos.platform.repository.WorkOrderRepository;
import com.vos.platform.web.dto.CreateWorkOrderRequest;
import com.vos.platform.web.dto.VerifyCallOrderRequest;
import com.vos.platform.web.dto.WorkOrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final CallOrderRepository callOrderRepository;
    private final PlatformTaskRepository platformTaskRepository;
    private final PhoneNumberRepository phoneNumberRepository;

    @Transactional
    public WorkOrderResponse createWorkOrder(CreateWorkOrderRequest request) {
        PlatformTask task = new PlatformTask();
        task.setType(OperationType.VERIFY_WORK_ORDER);
        task.setStatus(TaskStatus.RUNNING);
        task.setCreateBy(request.submitName());
        task.setTotalCount(request.records().size());
        platformTaskRepository.save(task);

        WorkOrder workOrder = new WorkOrder();
        workOrder.setOrderNumber("WO" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + UUID.randomUUID().toString().substring(0, 4));
        workOrder.setCalledNumber(request.records().isEmpty() ? null : request.records().get(0).calledNumber());
        workOrder.setDisplayNumbers(request.records().stream().map(CreateWorkOrderRequest.CallRecordItem::displayNumber).collect(Collectors.joining(",")));
        workOrder.setCallTimes(request.records().stream().map(item -> String.valueOf(item.callTime())).collect(Collectors.joining(",")));
        workOrder.setUrgent(request.urgent());
        workOrder.setStatus(WorkOrderStatus.CHECKING);
        workOrder.setTaskId(task.getId());
        workOrder.setSubmitName(request.submitName());
        workOrder.setSubmitTime(LocalDateTime.now());
        workOrderRepository.save(workOrder);

        int autoVerified = 0;
        for (CreateWorkOrderRequest.CallRecordItem item : request.records()) {
            CallOrder callOrder = new CallOrder();
            callOrder.setWorkOrderNumber(workOrder.getOrderNumber());
            callOrder.setCalledNumber(item.calledNumber());
            callOrder.setCallerNumber(item.displayNumber());
            callOrder.setCallTime(item.callTime());
            callOrder.setVirtualCaller(item.virtualCaller());
            callOrder.setLineProviderName(item.lineProviderName());
            callOrder.setGatewayName(item.gatewayName());

            PhoneNumber ownedNumber = phoneNumberRepository.findByPhoneNumber(item.displayNumber()).orElse(null);
            if (!item.virtualCaller() && ownedNumber != null) {
                callOrder.setStatus(CallOrderStatus.VERIFIED);
                callOrder.setRealCallerNumber(item.displayNumber());
                callOrder.setLineProviderName(ownedNumber.getLineProviderName());
                callOrder.setCheckResult("VERIFIED_OURS");
                autoVerified++;
            } else if (!item.virtualCaller()) {
                callOrder.setStatus(CallOrderStatus.WAIT_ASSIGN);
                callOrder.setCheckResult("PENDING_PROVIDER_CHECK");
            } else {
                callOrder.setStatus(CallOrderStatus.WAIT_CHECK);
                callOrder.setCheckResult("PENDING_PROVIDER_CHECK");
            }
            callOrderRepository.save(callOrder);
        }

        if (autoVerified == request.records().size()) {
            workOrder.setStatus(WorkOrderStatus.VERIFIED);
            workOrder.setFinishTime(LocalDateTime.now());
            task.setSuccessCount(request.records().size());
            task.setStatus(TaskStatus.SUCCESS);
        } else {
            task.setSuccessCount(autoVerified);
            task.setFailCount(request.records().size() - autoVerified);
            task.setStatus(autoVerified > 0 ? TaskStatus.PARTIAL_SUCCESS : TaskStatus.RUNNING);
        }

        platformTaskRepository.save(task);
        workOrderRepository.save(workOrder);
        return getWorkOrder(workOrder.getId());
    }

    @Transactional
    public WorkOrderResponse verifyCallOrder(Long workOrderId, Long callOrderId, VerifyCallOrderRequest request) {
        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() -> new IllegalArgumentException("WORK_ORDER_NOT_FOUND"));
        CallOrder callOrder = callOrderRepository.findById(callOrderId)
                .orElseThrow(() -> new IllegalArgumentException("CALL_ORDER_NOT_FOUND"));

        if (!callOrder.getWorkOrderNumber().equals(workOrder.getOrderNumber())) {
            throw new IllegalArgumentException("CALL_ORDER_NOT_IN_WORK_ORDER");
        }

        callOrder.setRealCallerNumber(request.realCallerNumber());
        callOrder.setCheckResult(request.checkResult());
        callOrder.setStatus(CallOrderStatus.VERIFIED);
        callOrderRepository.save(callOrder);

        List<CallOrder> allOrders = callOrderRepository.findByWorkOrderNumber(workOrder.getOrderNumber());
        boolean allVerified = allOrders.stream().allMatch(order -> order.getStatus() == CallOrderStatus.VERIFIED);
        if (allVerified) {
            workOrder.setStatus(WorkOrderStatus.COMPLETED);
            workOrder.setFinishTime(LocalDateTime.now());
            workOrderRepository.save(workOrder);

            PlatformTask task = platformTaskRepository.findById(workOrder.getTaskId()).orElse(null);
            if (task != null) {
                task.setStatus(TaskStatus.SUCCESS);
                task.setSuccessCount(allOrders.size());
                task.setFailCount(0);
                platformTaskRepository.save(task);
            }
        }

        return getWorkOrder(workOrderId);
    }

    @Transactional(readOnly = true)
    public WorkOrderResponse getWorkOrder(Long id) {
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("WORK_ORDER_NOT_FOUND"));
        List<WorkOrderResponse.CallOrderView> callOrders = callOrderRepository.findByWorkOrderNumber(workOrder.getOrderNumber()).stream()
                .map(item -> new WorkOrderResponse.CallOrderView(
                        item.getId(),
                        item.getCalledNumber(),
                        item.getCallerNumber(),
                        item.getCallTime(),
                        item.getVirtualCaller(),
                        item.getLineProviderName(),
                        item.getGatewayName(),
                        item.getRealCallerNumber(),
                        item.getStatus(),
                        item.getCheckResult()
                ))
                .toList();
        return new WorkOrderResponse(
                workOrder.getId(),
                workOrder.getOrderNumber(),
                workOrder.getStatus(),
                workOrder.getUrgent(),
                workOrder.getSubmitName(),
                workOrder.getSubmitTime(),
                workOrder.getFinishTime(),
                callOrders
        );
    }
}

