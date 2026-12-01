package com.codecraft.bevtrace.platform.analytics.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Logistics indicators of a period.
 */
@Schema(description = "Logistics indicators of a period. Percentages are expressed from 0 to 100.")
public record IndicatorsResource(@Schema(description = "On Time In Full: percentage of deliveries on time and complete.", example = "92.5") double otif,
                                 @Schema(description = "Percentage of the ordered units that were dispatched.", example = "97.1") double fillRate,
                                 @Schema(description = "Inventory Record Accuracy: percentage of reconciled batches without differences.", example = "98.4") double eri,
                                 @Schema(description = "Times the stock was renewed in the period.", example = "3.2") double inventoryRotation,
                                 @Schema(description = "Percentage of units lost (shrinkage).", example = "0.8") double shrinkageRate,
                                 @Schema(description = "false when the period has no operations to measure.", example = "true") boolean hasData) {
}
