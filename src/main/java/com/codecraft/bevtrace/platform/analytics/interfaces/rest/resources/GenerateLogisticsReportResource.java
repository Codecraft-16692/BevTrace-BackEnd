package com.codecraft.bevtrace.platform.analytics.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request body that asks for a logistics report.
 */
@Schema(description = "Period covered by the logistics report.")
public record GenerateLogisticsReportResource(@Schema(description = "First day of the period (yyyy-MM-dd).", example = "2026-11-01") @NotNull LocalDate periodStart,
                                              @Schema(description = "Last day of the period (yyyy-MM-dd), not before periodStart.", example = "2026-11-30") @NotNull LocalDate periodEnd) {
}
