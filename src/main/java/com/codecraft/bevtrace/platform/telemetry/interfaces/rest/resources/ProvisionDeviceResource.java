package com.codecraft.bevtrace.platform.telemetry.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request body that provisions a device in a vehicle.
 */
@Schema(description = "IoT device installed in a vehicle.")
public record ProvisionDeviceResource(@Schema(description = "Identifier of the vehicle; it must not have another device.", example = "1") @NotNull Long vehicleId,
                                      @Schema(description = "Identifier of the device model (see GET /api/v1/device-models).", example = "1") @NotNull Long modelId,
                                      @Schema(description = "Unique device code: 4 to 20 letters, digits or hyphens.", example = "DEV-001") @NotBlank @Pattern(regexp = "^[A-Za-z0-9-]{4,20}$") String deviceCode) {
}
