package com.codecraft.bevtrace.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body of the sign-up.
 */
@Schema(description = "New user account.")
public record SignUpResource(@Schema(description = "Identifier of the role of the new user (see GET /api/v1/roles).", example = "2") @NotNull Long roleId,
                             @Schema(description = "Full name.", example = "Ana Torres") @NotBlank String name,
                             @Schema(description = "E-mail used to sign in; it must not be registered.", example = "ana.torres@company.com") @NotBlank String email,
                             @Schema(description = "Contact phone (optional).", example = "+51 999 888 777") String phone,
                             @Schema(description = "Password of the new account.") @NotBlank String password) {
}
