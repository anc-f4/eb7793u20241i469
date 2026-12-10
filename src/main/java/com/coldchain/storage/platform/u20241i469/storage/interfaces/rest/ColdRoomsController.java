package com.coldchain.storage.platform.u20241i469.storage.interfaces.rest;

import com.coldchain.storage.platform.u20241i469.storage.domain.model.queries.GetAllColdRoomsQuery;
import com.coldchain.storage.platform.u20241i469.storage.domain.services.ColdRoomQueryService;
import com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.resources.ColdRoomResource;
import com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.transform.ColdRoomResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller exposing read operations for {@code ColdRoom} aggregates.
 *
 * @author Ana Camila Patricio Farias
 */
@RestController
@RequestMapping(value = "/api/v1/cold-rooms", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Cold Rooms", description = "Operations for querying refrigerated cold rooms")
@RequiredArgsConstructor
public class ColdRoomsController {

    private final ColdRoomQueryService coldRoomQueryService;

    /**
     * Retrieves all cold rooms including {@code activeBookingId} (even if null) and calculated {@code roomStatus}.
     *
     * @return HTTP 200 OK with list of {@link ColdRoomResource}
     */
    @GetMapping
    @Operation(
            summary = "Get all cold rooms",
            description = "Retrieves all cold rooms with availableCapacity, activeBookingId (even when null), and calculated roomStatus."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cold rooms retrieved successfully")
    })
    public ResponseEntity<List<ColdRoomResource>> getAllColdRooms() {
        var coldRooms = coldRoomQueryService.handle(new GetAllColdRoomsQuery());
        var resources = coldRooms.stream()
                .map(ColdRoomResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }
}
