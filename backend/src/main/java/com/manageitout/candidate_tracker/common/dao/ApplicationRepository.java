package com.manageitout.candidate_tracker.common.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.common.models.Application;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {
}
