package com.vos.platform.web;

import com.vos.platform.service.WorkOrderService;
import com.vos.platform.web.dto.CreateWorkOrderRequest;
import com.vos.platform.web.dto.VerifyCallOrderRequest;
import com.vos.platform.web.dto.WorkOrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @PostMapping
    public WorkOrderResponse createWorkOrder(@Valid @RequestBody CreateWorkOrderRequest request) {
        return workOrderService.createWorkOrder(request);
    }

    @GetMapping("/{id}")
    public WorkOrderResponse getWorkOrder(@PathVariable Long id) {
        return workOrderService.getWorkOrder(id);
    }

    @PatchMapping("/{workOrderId}/call-orders/{callOrderId}/verify")
    public WorkOrderResponse verifyCallOrder(@PathVariable Long workOrderId,
                                             @PathVariable Long callOrderId,
                                             @Valid @RequestBody VerifyCallOrderRequest request) {
        return workOrderService.verifyCallOrder(workOrderId, callOrderId, request);
    }
}

