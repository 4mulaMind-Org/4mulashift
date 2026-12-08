package com.mulashift.lead.dto;

import java.time.Instant;
import java.time.LocalDate;

public record LeadResponse(
        Long id,
        Long cityId,
        String pickupAddress,
        String dropAddress,
        LocalDate moveDate,
        int volumeCft,
        int weightKg,
        String status,
        String requiredVehicleType,
        Instant createdAt) {
}
