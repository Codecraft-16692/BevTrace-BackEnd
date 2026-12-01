package com.codecraft.bevtrace.platform.incident.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body that registers a corrective action.
 */
@Schema(description = "Corrective action applied to an incident.")
public record RegisterCorrectiveActionResource(@Schema(description = "What was done to correct the incident (at least 10 characters).", example = "Cargo moved to a refrigerated backup truck") @NotBlank @Size(min = 10) String description) {
}
