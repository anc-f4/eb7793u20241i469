package com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.transform;

import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.ColdRoom;
import com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.resources.ColdRoomResource;
import com.coldchain.storage.platform.u20241i469.storage.interfaces.rest.resources.StorageCapacityResource;

/**
 * Assembler mapping {@link ColdRoom} domain aggregates to {@link ColdRoomResource} DTOs.
 *
 * @author Ana Camila Patricio Farias
 */
public final class ColdRoomResourceFromEntityAssembler {

    private ColdRoomResourceFromEntityAssembler() {}

    /**
     * Converts a {@link ColdRoom} aggregate into a {@link ColdRoomResource}.
     *
     * @param entity domain aggregate
     * @return REST resource
     */
    public static ColdRoomResource toResourceFromEntity(ColdRoom entity) {
        var capacityResource = new StorageCapacityResource(
                entity.getAvailableCapacity().amount(),
                entity.getAvailableCapacity().unit()
        );
        return new ColdRoomResource(
                entity.getId(),
                entity.getRoomCode(),
                entity.getLocationCode(),
                capacityResource,
                entity.getActiveBookingId(),
                entity.getRoomStatus()
        );
    }
}
