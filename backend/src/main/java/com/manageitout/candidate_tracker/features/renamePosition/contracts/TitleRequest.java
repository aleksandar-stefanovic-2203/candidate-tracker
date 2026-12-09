package com.manageitout.candidate_tracker.features.renamePosition.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

public record TitleRequest (
    @Schema(description = "Name of the job position.", example = "Software Engineer")
    String title
) {}
