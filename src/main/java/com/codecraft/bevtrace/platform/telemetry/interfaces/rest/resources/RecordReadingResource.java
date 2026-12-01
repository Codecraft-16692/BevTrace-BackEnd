package com.codecraft.bevtrace.platform.telemetry.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Request body of a device reading (sent by the IoT gateway).
 */
@Schema(description = "Telemetry reading sent by an IoT device.")
public record RecordReadingResource(@Schema(description = "Identifier of the device that sends the reading.", example = "1") @NotNull Long deviceId,
                                    @Schema(description = "Latitude in decimal degrees, between -90 and 90.", example = "-12.0464") @DecimalMin("-90") @DecimalMax("90") double latitude,
                                    @Schema(description = "Longitude in decimal degrees, between -180 and 180.", example = "-77.0428") @DecimalMin("-180") @DecimalMax("180") double longitude,
                                    @Schema(description = "Speed in km/h, zero or greater.", example = "45.5") @DecimalMin("0") double speed,
                                    @Schema(description = "Cargo temperature in degrees Celsius.", example = "6.2") double temperature,
                                    @Schema(description = "Moment of the reading (ISO-8601, UTC). The server time is used when it is omitted.", example = "2026-11-29T14:30:00Z") Instant timestamp) {
}
