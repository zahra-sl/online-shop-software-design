package org.example.model;

import java.time.LocalDateTime;

public record InventoryChange(
        long managerId, int previousStock, int newStock, LocalDateTime changedAt) {
}
