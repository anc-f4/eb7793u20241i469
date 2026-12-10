package com.coldchain.storage.platform.u20241i469.storage.domain.services;

import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.ColdRoom;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.queries.GetAllColdRoomsQuery;

import java.util.List;


public interface ColdRoomQueryService {

    List<ColdRoom> handle(GetAllColdRoomsQuery query);
}
