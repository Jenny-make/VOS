package com.vos.platform.service;

import com.vos.platform.domain.EventOutbox;
import com.vos.platform.domain.RoutingProjection;
import com.vos.platform.repository.RoutingProjectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoutingProjectionService {

    private final RoutingProjectionRepository routingProjectionRepository;

    public void apply(EventOutbox outbox, String phoneNumber, String gatewayName, String lineProviderName, String effectiveStatus) {
        RoutingProjection projection = routingProjectionRepository.findBySourceEventId(outbox.getEventId())
                .orElseGet(RoutingProjection::new);
        projection.setPhoneNumber(phoneNumber);
        projection.setGatewayName(gatewayName);
        projection.setLineProviderName(lineProviderName);
        projection.setOperationType(outbox.getEventType());
        projection.setEffectiveStatus(effectiveStatus);
        projection.setSourceEventId(outbox.getEventId());
        projection.setLastSyncTime(LocalDateTime.now());
        routingProjectionRepository.save(projection);
    }

    public List<RoutingProjection> findByPhoneNumber(String phoneNumber) {
        return routingProjectionRepository.findByPhoneNumber(phoneNumber);
    }
}

