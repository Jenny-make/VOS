package com.vos.platform.repository;

import com.vos.platform.domain.CallOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CallOrderRepository extends JpaRepository<CallOrder, Long> {

    List<CallOrder> findByWorkOrderNumber(String workOrderNumber);
}

