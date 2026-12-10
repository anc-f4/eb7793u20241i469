package com.coldchain.storage.platform.u20241i469.storage.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StorageCapacityEmbeddable {

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String unit;
}
