package com.manageitout.candidate_tracker.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.models.Application;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {
}
