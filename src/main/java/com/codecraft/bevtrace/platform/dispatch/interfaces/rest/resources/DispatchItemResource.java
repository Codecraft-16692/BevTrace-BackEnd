package com.codecraft.bevtrace.platform.dispatch.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import com.codecraft.bevtrace.platform.dispatch.domain.model.valueobjects.DispatchPriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * Request body: DispatchItem.
 */
@Schema(description = "Batch and units included in a dispatch order.")
public record DispatchItemResource(@Schema(description = "Identifier of an available batch.", example = "1") @NotNull Long batchId,
                                   @Schema(description = "Units to dispatch, at least 1 and not more than the batch stock.", example = "200") @Min(1) int quantity) {
}
