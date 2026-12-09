package com.manageitout.candidate_tracker.features.position.updateActive.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

public record ActiveRequest (
    @Schema(description = "Whether the job position is active.", example = "true")
    Boolean active
) {}
