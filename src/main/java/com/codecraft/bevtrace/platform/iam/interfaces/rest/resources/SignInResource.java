package com.codecraft.bevtrace.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body of the sign-in.
 */
@Schema(description = "Credentials of a registered user.")
public record SignInResource(@Schema(description = "E-mail of the user.", example = "manager@company.com") @NotBlank String email,
                             @Schema(description = "Password of the user.") @NotBlank String password) {
}
