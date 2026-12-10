package com.coldchain.storage.platform.u20241i469.storage.domain.repositories;

import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.ColdRoom;

import java.util.List;
import java.util.Optional;

public interface ColdRoomRepository {
    List<ColdRoom> findAll();

    Optional<ColdRoom> findById(Long id);

    ColdRoom save(ColdRoom coldRoom);

    boolean isEmpty();
}