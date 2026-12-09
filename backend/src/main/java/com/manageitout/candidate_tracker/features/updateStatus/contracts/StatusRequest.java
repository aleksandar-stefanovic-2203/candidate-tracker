package com.manageitout.candidate_tracker.features.updateStatus.contracts;

import com.manageitout.candidate_tracker.common.models.ApplicationStatus;

public record StatusRequest (
    ApplicationStatus status
) {}
