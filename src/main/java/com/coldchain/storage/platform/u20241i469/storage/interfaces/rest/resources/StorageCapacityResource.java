package com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * REST resource representing storage capacity in requests and responses.
 *
 * @param amount numeric capacity amount
 * @param unit   measurement unit ({@code KG} or {@code TON})
 * @author Ana Camila Patricio Farias
 */
@Schema(description = "Storage mass capacity representation")
public record StorageCapacityResource(
        @NotNull(message = "Capacity amount is required")
        @Schema(description = "Numeric capacity amount", example = "500.00")
        BigDecimal amount,

        @NotBlank(message = "Capacity unit is required")
        @Schema(description = "Measurement unit (KG or TON)", example = "KG")
        String unit
) {}
