package com.vos.platform.repository;

import com.vos.platform.domain.PhoneNumberGatewayRouting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PhoneNumberGatewayRoutingRepository extends JpaRepository<PhoneNumberGatewayRouting, Long> {

    Optional<PhoneNumberGatewayRouting> findByPhoneIdAndGatewayName(Long phoneId, String gatewayName);
}

