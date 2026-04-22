package com.vos.platform.web;

import com.vos.platform.service.RoutingProjectionService;
import com.vos.platform.web.dto.RoutingProjectionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projections")
@RequiredArgsConstructor
public class RoutingProjectionController {

    private final RoutingProjectionService routingProjectionService;

    @GetMapping("/routing")
    public List<RoutingProjectionResponse> getRoutingProjection(@RequestParam String phoneNumber) {
        return routingProjectionService.findByPhoneNumber(phoneNumber).stream()
                .map(item -> new RoutingProjectionResponse(
                        item.getId(),
                        item.getPhoneNumber(),
                        item.getGatewayName(),
                        item.getLineProviderName(),
                        item.getOperationType(),
                        item.getEffectiveStatus(),
                        item.getSourceEventId(),
                        item.getLastSyncTime()
                ))
                .toList();
    }
}
