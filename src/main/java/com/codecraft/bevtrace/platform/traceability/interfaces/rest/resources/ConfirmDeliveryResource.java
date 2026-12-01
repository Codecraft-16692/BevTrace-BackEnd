package com.codecraft.bevtrace.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body that confirms a delivery.
 */
@Schema(description = "Confirmation of a delivery at the destination.")
public record ConfirmDeliveryResource(@Schema(description = "Full name of the person who receives the cargo (at least 3 characters).", example = "Carlos Ramos") @NotBlank @Size(min = 3) String receivedBy) {
}
