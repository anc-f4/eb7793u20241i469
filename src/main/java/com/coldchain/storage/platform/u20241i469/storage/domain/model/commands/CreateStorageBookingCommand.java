package com.coldchain.storage.platform.u20241i469.storage.domain.model.commands;
import com.coldchain.storage.platform.u20241i469.shared.domain.model.valueobjects.StorageCapacity;
import org.jspecify.annotations.NullMarked;

import java.time.LocalDateTime;

@NullMarked
public record CreateStorageBookingCommand(
        Long roomId,
        String customerCode,
        StorageCapacity requestedCapacity,
        LocalDateTime requestedAt
) {}
