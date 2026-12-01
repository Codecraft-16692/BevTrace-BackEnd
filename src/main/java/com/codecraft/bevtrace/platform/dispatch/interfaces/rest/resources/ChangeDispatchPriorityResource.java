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
 * Request body: ChangeDispatchPriority.
 */
@Schema(description = "New priority of a dispatch order.")
public record ChangeDispatchPriorityResource(@Schema(description = "Dispatch priority: STANDARD, URGENT or LOGISTICS.", example = "URGENT") @NotNull DispatchPriority priority) {
}
