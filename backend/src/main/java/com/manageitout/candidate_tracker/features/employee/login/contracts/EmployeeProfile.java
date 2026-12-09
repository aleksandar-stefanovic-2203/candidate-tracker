package com.manageitout.candidate_tracker.features.employee.login.contracts;


public record EmployeeProfile (
    Integer id,
    String name,
    String email
) {}
