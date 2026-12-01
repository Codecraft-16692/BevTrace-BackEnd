package com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request body that receives a batch by its scanned code.
 */
@Schema(description = "Scan of a batch at the warehouse entrance.")
public record ReceiveBatchResource(@Schema(description = "Batch number read by the scanner: 4 to 30 letters, digits or hyphens.", example = "LOT-2026-001") @NotBlank @Pattern(regexp = "^[A-Za-z0-9-]{4,30}$") String scanCode) {
}
