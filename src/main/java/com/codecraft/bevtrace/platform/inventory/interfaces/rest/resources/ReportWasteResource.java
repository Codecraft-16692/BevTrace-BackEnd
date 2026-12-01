package com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body that reports a waste.
 */
@Schema(description = "Units lost from a batch (shrinkage).")
public record ReportWasteResource(@Schema(description = "Identifier of the batch.", example = "1") @NotNull Long batchId,
                                  @Schema(description = "Units lost, at least 1 and not more than the current stock.", example = "12") @Min(1) int quantity,
                                  @Schema(description = "Cause of the loss.", example = "Broken bottles") @NotBlank String reason) {
}
