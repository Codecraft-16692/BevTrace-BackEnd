package com.codecraft.bevtrace.platform.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Request body that runs a reconciliation.
 */
@Schema(description = "Physical count of batches compared with the system stock.")
public record RunReconciliationResource(@Schema(description = "One line per counted batch (at least one).") @NotEmpty List<@Valid CountLine> counts) {

    /**
     * Count of one batch.
     */
    @Schema(description = "Count of one batch.")
    public record CountLine(@Schema(description = "Identifier of the counted batch.", example = "1") @NotNull Long batchId,
                            @Schema(description = "Units physically counted, zero or greater.", example = "948") @Min(0) int countedQty) {
    }
}
