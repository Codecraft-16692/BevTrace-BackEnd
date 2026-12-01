package com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body that resolves a discrepancy.
 */
@Schema(description = "Resolution of an inventory discrepancy.")
public record ResolveDiscrepancyResource(@Schema(description = "How the difference was explained or fixed.", example = "Units found in zone B") @NotBlank String note) {
}
