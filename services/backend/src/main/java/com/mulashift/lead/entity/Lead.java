package com.mulashift.lead.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "leads")
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "city_id", nullable = false)
    private Long cityId;

    @Column(name = "lead_type", nullable = false, length = 30)
    private String leadType;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "pickup_address", nullable = false, length = 500)
    private String pickupAddress;

    @Column(name = "drop_address", nullable = false, length = 500)
    private String dropAddress;

    @Column(name = "move_date", nullable = false)
    private LocalDate moveDate;

    @Column(name = "volume_cft", nullable = false)
    private int volumeCft;

    @Column(name = "weight_kg", nullable = false)
    private int weightKg;

    @Column(name = "required_vehicle_type", length = 20)
    private String requiredVehicleType;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Lead() {
    }

    public Lead(
            Long customerId,
            Long cityId,
            String pickupAddress,
            String dropAddress,
            LocalDate moveDate,
            int volumeCft,
            int weightKg,
            String requiredVehicleType,
            String idempotencyKey) {
        this.customerId = customerId;
        this.cityId = cityId;
        this.leadType = "MOVING";
        this.status = "NEW";
        this.pickupAddress = pickupAddress;
        this.dropAddress = dropAddress;
        this.moveDate = moveDate;
        this.volumeCft = volumeCft;
        this.weightKg = weightKg;
        this.requiredVehicleType = requiredVehicleType;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getCityId() {
        return cityId;
    }

    public String getStatus() {
        return status;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public String getDropAddress() {
        return dropAddress;
    }

    public LocalDate getMoveDate() {
        return moveDate;
    }

    public int getVolumeCft() {
        return volumeCft;
    }

    public int getWeightKg() {
        return weightKg;
    }

    public String getRequiredVehicleType() {
        return requiredVehicleType;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean hasSameRequestData(
            Long requestedCityId,
            String requestedPickupAddress,
            String requestedDropAddress,
            LocalDate requestedMoveDate,
            int requestedVolumeCft,
            int requestedWeightKg) {
        return cityId.equals(requestedCityId)
                && pickupAddress.equals(requestedPickupAddress)
                && dropAddress.equals(requestedDropAddress)
                && moveDate.equals(requestedMoveDate)
                && volumeCft == requestedVolumeCft
                && weightKg == requestedWeightKg;
    }
}
