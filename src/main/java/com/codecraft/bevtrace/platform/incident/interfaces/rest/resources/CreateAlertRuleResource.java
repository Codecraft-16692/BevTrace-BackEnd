package com.codecraft.bevtrace.platform.incident.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import com.codecraft.bevtrace.platform.incident.domain.model.valueobjects.ConditionType;
import com.codecraft.bevtrace.platform.incident.domain.model.valueobjects.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body that creates an alert rule.
 */
@Schema(description = "Rule evaluated by the incident detection.")
public record CreateAlertRuleResource(@Schema(description = "Condition to evaluate: TEMPERATURE_MAX, SIGNAL_LOSS_MINUTES or DELAY_MINUTES.", example = "TEMPERATURE_MAX") @NotNull ConditionType conditionType,
                                      @Schema(description = "Limit that raises the incident (degrees Celsius or minutes, depending on the condition).", example = "8.0") @NotNull Double threshold,
                                      @Schema(description = "Severity of the incidents raised by the rule: MEDIUM, HIGH or CRITICAL.", example = "HIGH") @NotNull Severity severity,
                                      @Schema(description = "Short explanation of the rule.", example = "Cold chain above 8 °C") @NotBlank String description) {
}
