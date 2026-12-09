package com.manageitout.candidate_tracker.features.position.add.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

public record PositionRequest(
    @Schema(description = "Name of the job position.", example = "Software Engineer")
    String title
) {}
