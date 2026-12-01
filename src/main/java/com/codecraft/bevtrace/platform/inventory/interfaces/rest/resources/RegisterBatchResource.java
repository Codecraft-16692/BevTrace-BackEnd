package com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

/**
 * Request body that announces a batch.
 */
@Schema(description = "Batch announced by the plant before it arrives at the warehouse.")
public record RegisterBatchResource(@Schema(description = "Identifier of the product.", example = "1") @NotNull Long productId,
                                    @Schema(description = "Identifier of the warehouse zone that will store the batch.", example = "1") @NotNull Long zoneId,
                                    @Schema(description = "Unique batch number: 4 to 30 letters, digits or hyphens.", example = "LOT-2026-001") @NotBlank @Pattern(regexp = "^[A-Za-z0-9-]{4,30}$") String batchNumber,
                                    @Schema(description = "Units announced, at least 1.", example = "1000") @Min(1) int initialQty,
                                    @Schema(description = "Expiration date (yyyy-MM-dd).", example = "2027-01-15") @NotNull LocalDate expirationDate) {
}
