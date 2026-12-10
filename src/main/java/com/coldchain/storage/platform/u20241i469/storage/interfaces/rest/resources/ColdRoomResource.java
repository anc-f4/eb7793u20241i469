package com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.resources;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.valueobjects.RoomStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * REST response resource representing a {@code ColdRoom} with calculated {@code roomStatus}
 * and {@code activeBookingId} (always serialized, even when null), excluding auditing and version fields.
 *
 * @param id                cold room identifier
 * @param roomCode          unique cold room code
 * @param locationCode      logistics center location code
 * @param availableCapacity available capacity for new bookings
 * @param activeBookingId   currently active booking ID (nullable)
 * @param roomStatus        dynamically calculated status ({@code AVAILABLE} or {@code UNAVAILABLE})
 * @author Ana Camila Patricio Farias
 */
@Schema(description = "Cold room details and calculated availability status")
public record ColdRoomResource(
        @Schema(description = "Cold room identifier", example = "1")
        Long id,

        @Schema(description = "Unique cold room code", example = "CC-420001")
        String roomCode,

        @Schema(description = "Logistics center location code", example = "LIM01")
        String locationCode,

        @Schema(description = "Available storage capacity")
        StorageCapacityResource availableCapacity,

        @JsonInclude(JsonInclude.Include.ALWAYS)
        @Schema(description = "Active booking ID locking the reception point (null when free)", nullable = true)
        Long activeBookingId,

        @Schema(description = "Calculated room availability status", example = "AVAILABLE")
        RoomStatus roomStatus
) {}
