package com.codecraft.bevtrace.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body that registers a rejected delivery.
 */
@Schema(description = "Rejection of a delivery at the destination.")
public record RejectDeliveryResource(@Schema(description = "Reason of the rejection (at least 5 characters).", example = "Damaged pallets") @NotBlank @Size(min = 5) String reason) {
}
