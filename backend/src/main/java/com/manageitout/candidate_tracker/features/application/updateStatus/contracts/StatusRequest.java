package com.manageitout.candidate_tracker.features.application.updateStatus.contracts;

import com.manageitout.candidate_tracker.common.models.ApplicationStatus;

public record StatusRequest (
    ApplicationStatus status
) {}
