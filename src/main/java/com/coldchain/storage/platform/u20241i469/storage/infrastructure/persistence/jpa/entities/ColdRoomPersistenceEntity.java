package com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities;

import com.coldchain.storage.platform.u20241i469.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ColdRoomPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false, unique = true, length = 9)
    private String roomCode;

    @Column(nullable = false, length = 50)
    private String locationCode;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "available_capacity_amount", nullable = false, precision = 15, scale = 2)),
            @AttributeOverride(name = "unit", column = @Column(name = "available_capacity_unit", nullable = false, length = 10))
    })
    private StorageCapacityEmbeddable availableCapacity;

    @Column
    private Long activeBookingId;

    @Version
    @Column(nullable = false)
    private Long version;

    public ColdRoomPersistenceEntity(
            Long id,
            String roomCode,
            String locationCode,
            StorageCapacityEmbeddable availableCapacity,
            Long activeBookingId,
            Long version
    ) {
        setId(id);
        this.roomCode = roomCode;
        this.locationCode = locationCode;
        this.availableCapacity = availableCapacity;
        this.activeBookingId = activeBookingId;
        this.version = version;
    }
}
