package com.manageitout.candidate_tracker.features.register.contracts;

public record EmployeeProvisioningRequest (
    String name,
    String email,
    String password
) {}
