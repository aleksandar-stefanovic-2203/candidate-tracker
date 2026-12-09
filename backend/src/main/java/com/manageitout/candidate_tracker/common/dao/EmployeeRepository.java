package com.manageitout.candidate_tracker.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.models.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

	Optional<Employee> findFirstByEmailIgnoreCase(String email);
}
