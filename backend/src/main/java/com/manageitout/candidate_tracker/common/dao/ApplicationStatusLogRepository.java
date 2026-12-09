package com.manageitout.candidate_tracker.common.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.common.models.ApplicationStatusLog;

public interface ApplicationStatusLogRepository extends JpaRepository<ApplicationStatusLog, Integer> {

	List<ApplicationStatusLog> findByApplicationId(Integer applicationId);
}
