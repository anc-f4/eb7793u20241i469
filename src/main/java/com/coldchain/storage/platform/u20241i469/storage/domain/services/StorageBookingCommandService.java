package com.coldchain.storage.platform.u20241i469.storage.domain.services;

import com.coldchain.storage.platform.u20241i469.shared.application.result.ApplicationError;
import com.coldchain.storage.platform.u20241i469.shared.application.result.Result;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates.StorageBooking;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.commands.CreateStorageBookingCommand;


public interface StorageBookingCommandService {

    Result<StorageBooking, ApplicationError> handle(CreateStorageBookingCommand command);
}
