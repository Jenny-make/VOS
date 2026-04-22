package com.vos.platform.repository;

import com.vos.platform.domain.PlatformTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlatformTaskRepository extends JpaRepository<PlatformTask, Long> {
}

