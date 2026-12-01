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
 * Request body: AssignVehicle.
 */
@Schema(description = "Vehicle assigned to a dispatch order.")
public record AssignVehicleResource(@Schema(description = "Identifier of an available transport vehicle with enough capacity.", example = "1") @NotNull Long vehicleId) {
}
