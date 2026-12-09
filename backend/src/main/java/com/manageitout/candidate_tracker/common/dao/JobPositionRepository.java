package com.manageitout.candidate_tracker.common.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.common.models.JobPosition;

public interface JobPositionRepository extends JpaRepository<JobPosition, Integer> {

	List<JobPosition> findByActive(boolean active);

	boolean existsByTitleIgnoreCase(String title);

	boolean existsByTitleIgnoreCaseAndIdNot(String title, Integer id);
}
