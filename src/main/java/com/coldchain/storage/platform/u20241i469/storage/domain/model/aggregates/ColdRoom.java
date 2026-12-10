package com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates;

import com.coldchain.storage.platform.u20241i469.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.coldchain.storage.platform.u20241i469.shared.domain.model.valueobjects.StorageCapacity;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.valueobjects.RoomStatus;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

@Getter
public class ColdRoom extends AbstractDomainAggregateRoot<ColdRoom> {

    private static final Pattern ROOM_CODE_PATTERN = Pattern.compile("^CC-\\d{6}$");

    @Nullable
    private final Long id;
    private final String roomCode;
    private final String locationCode;
    private StorageCapacity availableCapacity;
    @Nullable
    private Long activeBookingId;

    public ColdRoom(
            @Nullable Long id,
            String roomCode,
            String locationCode,
            StorageCapacity availableCapacity,
            @Nullable Long activeBookingId
    ) {
        if (roomCode == null || !ROOM_CODE_PATTERN.matcher(roomCode).matches()) {
            throw new IllegalArgumentException("roomCode must match format CC-XXXXXX.");
        }
        if (locationCode == null || locationCode.isBlank()) {
            throw new IllegalArgumentException("locationCode is required.");
        }
        if (availableCapacity == null) {
            throw new IllegalArgumentException("availableCapacity is required.");
        }
        this.id = id;
        this.roomCode = roomCode;
        this.locationCode = locationCode;
        this.availableCapacity = availableCapacity;
        this.activeBookingId = activeBookingId;
    }

    public RoomStatus getRoomStatus() {
        boolean hasPositiveCapacity = availableCapacity.amount().compareTo(BigDecimal.ZERO) > 0;
        return (hasPositiveCapacity && activeBookingId == null)
                ? RoomStatus.AVAILABLE
                : RoomStatus.UNAVAILABLE;
    }

    public boolean isEligibleForBooking() {
        return getRoomStatus() == RoomStatus.AVAILABLE;
    }

    public boolean hasProcessedBooking(Long bookingId) {
        return bookingId != null && Objects.equals(this.activeBookingId, bookingId);
    }


    public void allocateBooking(Long bookingId, StorageCapacity requestedCapacity) {
        if (bookingId == null || bookingId <= 0) {
            throw new IllegalArgumentException("bookingId must be a positive number.");
        }
        if (!isEligibleForBooking()) {
            throw new IllegalStateException("Cold room is not eligible for booking.");
        }
        this.availableCapacity = this.availableCapacity.subtract(requestedCapacity);
        this.activeBookingId = bookingId;
    }
}
