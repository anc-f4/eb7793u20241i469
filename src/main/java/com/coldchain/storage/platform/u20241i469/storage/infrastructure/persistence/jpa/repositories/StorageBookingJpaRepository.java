package com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.repositories;

import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities.StorageBookingPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StorageBookingJpaRepository extends JpaRepository<StorageBookingPersistenceEntity, Long> {
}
