package com.manageitout.candidate_tracker.features.getCurrentEmployee.contracts;

public record EmployeeProfile (
    Integer id,
    String name,
    String email
) {}
