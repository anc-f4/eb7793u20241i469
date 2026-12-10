package com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.adapters;

import com.coldchain.storage.platform.u20241i469.shared.domain.model.valueobjects.StorageCapacity;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.ColdRoom;
import com.coldchain.storage.platform.u20241i469.storage.domain.repositories.ColdRoomRepository;
import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities.ColdRoomPersistenceEntity;
import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities.StorageCapacityEmbeddable;
import com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.repositories.ColdRoomJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ColdRoomRepositoryAdapter implements ColdRoomRepository {

    private static final Object VERSION_MAP_KEY = new Object();

    private final ColdRoomJpaRepository jpaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<ColdRoom> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<ColdRoom> findById(Long id) {
        return jpaRepository.findById(id)
                .map(entity -> {
                    recordOriginalVersionIfAbsent(entity.getId(), entity.getVersion());
                    return toDomain(entity);
                });
    }

    @Override
    public ColdRoom save(ColdRoom coldRoom) {
        ColdRoomPersistenceEntity saved;
        if (coldRoom.getId() != null) {
            ColdRoomPersistenceEntity managed = jpaRepository.findById(coldRoom.getId())
                    .orElseThrow();
            Long originalVersion = getOriginalVersion(coldRoom.getId(), managed.getVersion());
            entityManager.detach(managed);
            managed.setVersion(originalVersion);
            managed.setAvailableCapacity(new StorageCapacityEmbeddable(
                    coldRoom.getAvailableCapacity().amount(),
                    coldRoom.getAvailableCapacity().unit()
            ));
            managed.setActiveBookingId(coldRoom.getActiveBookingId());
            saved = jpaRepository.saveAndFlush(managed);
        } else {
            ColdRoomPersistenceEntity entity = new ColdRoomPersistenceEntity(
                    null,
                    coldRoom.getRoomCode(),
                    coldRoom.getLocationCode(),
                    new StorageCapacityEmbeddable(
                            coldRoom.getAvailableCapacity().amount(),
                            coldRoom.getAvailableCapacity().unit()
                    ),
                    coldRoom.getActiveBookingId(),
                    null
            );
            saved = jpaRepository.saveAndFlush(entity);
        }
        return toDomain(saved);
    }

    @Override
    public boolean isEmpty() {
        return jpaRepository.count() == 0;
    }

    @SuppressWarnings("unchecked")
    private void recordOriginalVersionIfAbsent(Long id, Long version) {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || id == null || version == null) {
            return;
        }
        Map<Long, Long> versionMap = (Map<Long, Long>) TransactionSynchronizationManager.getResource(VERSION_MAP_KEY);
        if (versionMap == null) {
            versionMap = new HashMap<>();
            TransactionSynchronizationManager.bindResource(VERSION_MAP_KEY, versionMap);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (TransactionSynchronizationManager.hasResource(VERSION_MAP_KEY)) {
                        TransactionSynchronizationManager.unbindResource(VERSION_MAP_KEY);
                    }
                }
            });
        }
        versionMap.putIfAbsent(id, version);
    }

    @SuppressWarnings("unchecked")
    private Long getOriginalVersion(Long id, Long fallbackVersion) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            return fallbackVersion;
        }
        Map<Long, Long> versionMap = (Map<Long, Long>) TransactionSynchronizationManager.getResource(VERSION_MAP_KEY);
        if (versionMap == null) {
            return fallbackVersion;
        }
        return versionMap.getOrDefault(id, fallbackVersion);
    }

    private ColdRoom toDomain(ColdRoomPersistenceEntity entity) {
        StorageCapacity capacity = new StorageCapacity(
                entity.getAvailableCapacity().getAmount(),
                entity.getAvailableCapacity().getUnit()
        );
        return new ColdRoom(
                entity.getId(),
                entity.getRoomCode(),
                entity.getLocationCode(),
                capacity,
                entity.getActiveBookingId()
        );
    }
}
