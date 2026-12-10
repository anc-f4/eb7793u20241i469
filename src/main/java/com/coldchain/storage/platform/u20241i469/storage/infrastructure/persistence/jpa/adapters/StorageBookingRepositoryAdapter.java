package com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.adapters;

import com.coldchain.storage.platform.u20241i469.shared.domain.model.valueobjects.StorageCapacity;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.StorageBooking;
import com.coldchain.storage.platform.u20241i469.storage.domain.repositories.StorageBookingRepository;
import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities.StorageBookingPersistenceEntity;
import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities.StorageCapacityEmbeddable;
import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.repositories.StorageBookingJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StorageBookingRepositoryAdapter implements StorageBookingRepository {

    private final StorageBookingJpaRepository jpaRepository;

    @Override
    public StorageBooking save(StorageBooking booking) {
        StorageBookingPersistenceEntity entity = new StorageBookingPersistenceEntity(
                booking.getId(),
                booking.getRoomId(),
                booking.getCustomerCode(),
                new StorageCapacityEmbeddable(
                        booking.getRequestedCapacity().amount(),
                        booking.getRequestedCapacity().unit()
                ),
                booking.getBookingStatus(),
                booking.getRequestedAt()
        );
        StorageBookingPersistenceEntity saved = jpaRepository.saveAndFlush(entity);
        return new StorageBooking(
                saved.getId(),
                saved.getRoomId(),
                saved.getCustomerCode(),
                new StorageCapacity(
                        saved.getRequestedCapacity().getAmount(),
                        saved.getRequestedCapacity().getUnit()
                ),
                saved.getBookingStatus(),
                saved.getRequestedAt()
        );
    }
}
