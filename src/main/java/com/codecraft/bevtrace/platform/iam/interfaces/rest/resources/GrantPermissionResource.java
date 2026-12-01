package com.codecraft.bevtrace.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

/**
 * Request body that grants a role (and with it the access to its sections) to a user.
 */
@Schema(description = "Role granted to a user.")
public record GrantPermissionResource(@Schema(description = "Identifier of the role to grant (see GET /api/v1/roles).", example = "2") @NotNull Long roleId) {
}
