package com.coldchain.storage.platform.u20241i469.storage.application.internal.queryserices;


import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.ColdRoom;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.queries.GetAllColdRoomsQuery;
import com.coldchain.storage.platform.u20241i469.storage.domain.repositories.ColdRoomRepository;
import com.coldchain.storage.platform.u20241i469.storage.domain.services.ColdRoomQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ColdRoomQueryServiceImpl implements ColdRoomQueryService {

    private final ColdRoomRepository coldRoomRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ColdRoom> handle(GetAllColdRoomsQuery query) {
        return coldRoomRepository.findAll();
    }
}
