package com.codecraft.bevtrace.platform.subscription.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import com.codecraft.bevtrace.platform.subscription.domain.model.valueobjects.BillingPeriod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body of the plan checkout. Card 4000000000000002 is always declined.
 */
@Schema(description = "Subscription of a company to a plan.")
public record SubscribeResource(@Schema(description = "Legal name of the company.", example = "Distribuidora Andina SAC") @NotBlank String companyName,
                                @Schema(description = "Code of the plan (see GET /api/v1/subscription-plans).", example = "ESSENTIAL") @NotBlank String planCode,
                                @Schema(description = "Billing period: MONTHLY or YEARLY.", example = "MONTHLY") @NotNull BillingPeriod billingCycle,
                                @Schema(description = "Name printed on the card.", example = "Ana Torres") @NotBlank String cardHolder,
                                @Schema(description = "Card number used for the payment.") @NotBlank String cardNumber) {
}
