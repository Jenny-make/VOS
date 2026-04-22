package com.vos.platform.repository;

import com.vos.platform.domain.TaskDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskDetailRepository extends JpaRepository<TaskDetail, Long> {

    List<TaskDetail> findByTaskId(Long taskId);
}

