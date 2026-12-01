package com.codecraft.bevtrace.platform.incident.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

/**
 * Request body that enables or disables an alert rule.
 */
@Schema(description = "New state of an alert rule.")
public record UpdateAlertRuleStatusResource(@Schema(description = "true to enable the rule, false to disable it.", example = "false") @NotNull Boolean active) {
}
