package com.manageitout.candidate_tracker.common.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.common.models.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

	Optional<Employee> findFirstByEmailIgnoreCase(String email);
}
