package com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request body that adds a product to the catalogue.
 */
@Schema(description = "Product added to the catalogue.")
public record RegisterProductResource(@Schema(description = "Unique SKU code: 3 to 30 letters, digits or hyphens.", example = "AGU-625") @NotBlank @Pattern(regexp = "^[A-Za-z0-9-]{3,30}$") String skuCode,
                                      @Schema(description = "Commercial name of the product.", example = "Agua Mineral 625ml") @NotBlank String name,
                                      @Schema(description = "Product category.", example = "WATER") @NotBlank String category,
                                      @Schema(description = "Volume of one unit in millilitres, at least 1.", example = "625") @Min(1) int volumeMl,
                                      @Schema(description = "Type of packaging.", example = "PET") @NotBlank String packagingType) {
}
