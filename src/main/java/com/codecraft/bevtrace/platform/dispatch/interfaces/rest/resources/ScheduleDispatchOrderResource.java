package com.codecraft.bevtrace.platform.dispatch.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import com.codecraft.bevtrace.platform.dispatch.domain.model.valueobjects.DispatchPriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * Request body: ScheduleDispatchOrder.
 */
@Schema(description = "Dispatch order scheduled for a destination.")
public record ScheduleDispatchOrderResource(@Schema(description = "Identifier of the delivery destination (see GET /api/v1/delivery-destinations).", example = "1") @NotNull Long destinationId,
                                            @Schema(description = "Date of the dispatch (yyyy-MM-dd).", example = "2026-12-05") @NotNull LocalDate scheduledDate,
                                            @Schema(description = "Dispatch priority: STANDARD, URGENT or LOGISTICS.", example = "STANDARD") @NotNull DispatchPriority priority,
                                            @Schema(description = "Batches and units to dispatch (at least one).") @NotEmpty List<@Valid DispatchItemResource> items) {
}
