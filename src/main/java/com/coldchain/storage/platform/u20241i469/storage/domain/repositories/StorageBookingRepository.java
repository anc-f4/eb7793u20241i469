package com.coldchain.storage.platform.u20241i469.storage.domain.repositories;

import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.StorageBooking;


public interface StorageBookingRepository {

    StorageBooking save(StorageBooking booking);
}
