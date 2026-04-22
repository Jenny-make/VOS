package com.vos.platform.repository;

import com.vos.platform.domain.Gateway;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GatewayRepository extends JpaRepository<Gateway, Long> {

    Optional<Gateway> findByName(String name);
}

