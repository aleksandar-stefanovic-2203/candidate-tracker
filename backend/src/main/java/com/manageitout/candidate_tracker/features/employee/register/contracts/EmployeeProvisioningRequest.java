package com.manageitout.candidate_tracker.features.employee.register.contracts;

public record EmployeeProvisioningRequest (
    String name,
    String email,
    String password
) {}
