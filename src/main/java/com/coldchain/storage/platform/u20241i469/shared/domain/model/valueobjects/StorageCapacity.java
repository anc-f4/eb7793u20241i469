package com.coldchain.storage.platform.u20241i469.shared.domain.model.valueobjects;

import org.jspecify.annotations.NullMarked;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;


@NullMarked
public record StorageCapacity(BigDecimal amount, String unit) {

    private static final Set<String> ALLOWED_UNITS = Set.of("KG", "TON");
    private static final BigDecimal MAX_DECIMAL_15_2 = new BigDecimal("9999999999999.99");

    public StorageCapacity {
        if (amount == null) {
            throw new IllegalArgumentException("Capacity amount is required.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Capacity amount must be non-negative.");
        }
        BigDecimal normalized = amount.stripTrailingZeros();
        if (normalized.scale() > 2) {
            throw new IllegalArgumentException("Capacity amount must have at most two decimal places.");
        }
        if (amount.compareTo(MAX_DECIMAL_15_2) > 0) {
            throw new IllegalArgumentException("Capacity amount exceeds DECIMAL(15,2) maximum value.");
        }
        if (unit == null || !ALLOWED_UNITS.contains(unit)) {
            throw new IllegalArgumentException("Capacity unit must be KG or TON.");
        }
    }

    public boolean isStrictlyPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean hasSameUnit(StorageCapacity other) {
        return other != null && Objects.equals(this.unit, other.unit);
    }

    public StorageCapacity subtract(StorageCapacity other) {
        if (other == null) {
            throw new IllegalArgumentException("Capacity to subtract is required.");
        }
        if (!hasSameUnit(other)) {
            throw new IllegalArgumentException("Cannot subtract StorageCapacity with different units.");
        }
        BigDecimal remaining = this.amount.subtract(other.amount);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Resulting StorageCapacity cannot be negative.");
        }
        return new StorageCapacity(remaining, this.unit);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StorageCapacity that)) return false;
        return this.amount.compareTo(that.amount) == 0 && Objects.equals(this.unit, that.unit);
    }


    @Override
    public int hashCode() {
        BigDecimal canonicalAmount = amount.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : amount.stripTrailingZeros();
        return Objects.hash(canonicalAmount, unit);
    }
}
