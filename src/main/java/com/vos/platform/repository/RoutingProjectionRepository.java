package com.vos.platform.repository;

import com.vos.platform.domain.RoutingProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoutingProjectionRepository extends JpaRepository<RoutingProjection, Long> {

    Optional<RoutingProjection> findBySourceEventId(String sourceEventId);

    List<RoutingProjection> findByPhoneNumber(String phoneNumber);
}
