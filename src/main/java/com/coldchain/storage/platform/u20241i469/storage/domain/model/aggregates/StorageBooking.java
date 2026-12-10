package com.coldchain.storage.platform.u20241i469.storage.domain.model.aggregates;

import com.coldchain.storage.platform.u20241i469.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.coldchain.storage.platform.u20241i469.shared.domain.model.valueobjects.StorageCapacity;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.events.StorageBookingCreatedEvent;
import com.coldchain.storage.platform.u20241i469.storage.domain.model.valueobjects.BookingStatus;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.regex.Pattern;


@Getter
public class StorageBooking extends AbstractDomainAggregateRoot<StorageBooking> {

    public static final Pattern CUSTOMER_CODE_PATTERN = Pattern.compile("^[A-Z]{3}\\d{3}$");
    public static final ZoneId LIMA_ZONE = ZoneId.of("America/Lima");

    @Nullable
    private final Long id;
    private final Long roomId;
    private final String customerCode;
    private final StorageCapacity requestedCapacity;
    private final BookingStatus bookingStatus;
    private final LocalDateTime requestedAt;

    public StorageBooking(
            @Nullable Long id,
            Long roomId,
            String customerCode,
            StorageCapacity requestedCapacity,
            BookingStatus bookingStatus,
            LocalDateTime requestedAt
    ) {
        if (roomId == null || roomId <= 0) {
            throw new IllegalArgumentException("roomId must be a positive number.");
        }
        if (customerCode == null || !CUSTOMER_CODE_PATTERN.matcher(customerCode).matches()) {
            throw new IllegalArgumentException("customerCode must have 3 uppercase letters followed by 3 digits.");
        }
        if (requestedCapacity == null || !requestedCapacity.isStrictlyPositive()) {
            throw new IllegalArgumentException("requestedCapacity must be strictly positive.");
        }
        if (bookingStatus == null) {
            throw new IllegalArgumentException("bookingStatus is required.");
        }
        if (requestedAt == null) {
            throw new IllegalArgumentException("requestedAt is required.");
        }
        if (requestedAt.isAfter(LocalDateTime.now(LIMA_ZONE))) {
            throw new IllegalArgumentException("requestedAt cannot be in the future.");
        }

        this.id = id;
        this.roomId = roomId;
        this.customerCode = customerCode;
        this.requestedCapacity = requestedCapacity;
        this.bookingStatus = bookingStatus;
        this.requestedAt = requestedAt;
    }

    public static StorageBooking createPending(
            Long roomId,
            String customerCode,
            StorageCapacity requestedCapacity,
            LocalDateTime requestedAt
    ) {
        return new StorageBooking(null, roomId, customerCode, requestedCapacity, BookingStatus.PENDING, requestedAt);
    }

    public void recordBookingCreatedEvent() {
        if (this.id == null) {
            throw new IllegalStateException("Cannot register StorageBookingCreatedEvent without a generated booking ID.");
        }
        registerDomainEvent(new StorageBookingCreatedEvent(
                this.roomId,
                this.id,
                this.requestedCapacity,
                this.requestedAt
        ));
    }
}
