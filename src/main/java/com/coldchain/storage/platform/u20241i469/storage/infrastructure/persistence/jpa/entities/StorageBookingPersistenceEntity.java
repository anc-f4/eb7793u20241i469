package com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities;

import com.coldchain.storage.platform.u20241i469.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.valueobjects.BookingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class StorageBookingPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false)
    private Long roomId;

    @Column(nullable = false, length = 6)
    private String customerCode;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "requested_capacity_amount", nullable = false, precision = 15, scale = 2)),
            @AttributeOverride(name = "unit", column = @Column(name = "requested_capacity_unit", nullable = false, length = 10))
    })
    private StorageCapacityEmbeddable requestedCapacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus bookingStatus;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    public StorageBookingPersistenceEntity(
            Long id,
            Long roomId,
            String customerCode,
            StorageCapacityEmbeddable requestedCapacity,
            BookingStatus bookingStatus,
            LocalDateTime requestedAt
    ) {
        setId(id);
        this.roomId = roomId;
        this.customerCode = customerCode;
        this.requestedCapacity = requestedCapacity;
        this.bookingStatus = bookingStatus;
        this.requestedAt = requestedAt;
    }
}
