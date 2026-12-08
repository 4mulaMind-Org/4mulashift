package com.mulashift.lead.service;

import java.util.List;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mulashift.city.service.CityService;
import com.mulashift.lead.dto.CreateLeadRequest;
import com.mulashift.lead.dto.LeadResponse;
import com.mulashift.lead.entity.Lead;
import com.mulashift.lead.exception.IdempotencyKeyReusedException;
import com.mulashift.lead.exception.InvalidIdempotencyKeyException;
import com.mulashift.lead.exception.LeadNotFoundException;
import com.mulashift.lead.mapper.LeadMapper;
import com.mulashift.lead.repository.LeadRepository;
import com.mulashift.vehicle.service.VehicleMatchingService;

@Service
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final CityService cityService;
    private final VehicleMatchingService vehicleMatchingService;
    private final LeadMapper leadMapper;

    public LeadServiceImpl(
            LeadRepository leadRepository,
            CityService cityService,
            VehicleMatchingService vehicleMatchingService,
            LeadMapper leadMapper) {
        this.leadRepository = leadRepository;
        this.cityService = cityService;
        this.vehicleMatchingService = vehicleMatchingService;
        this.leadMapper = leadMapper;
    }

    @Override
    @Transactional
    public LeadResponse create(Long customerId, String idempotencyKey, CreateLeadRequest request) {
        String key = normalizeKey(idempotencyKey);
        String pickupAddress = request.pickupAddress().trim();
        String dropAddress = request.dropAddress().trim();

        var existingLead = leadRepository.findByCustomerIdAndIdempotencyKey(customerId, key);
        if (existingLead.isPresent()) {
            Lead existing = existingLead.get();
            if (existing.hasSameRequestData(request.cityId(), pickupAddress, dropAddress,
                    request.moveDate(), request.volumeCft(), request.weightKg())) {
                return leadMapper.toResponse(existing);
            }
            throw new IdempotencyKeyReusedException();
        }

        cityService.getActiveById(request.cityId());
        String vehicleType = vehicleMatchingService
                .match(request.volumeCft(), request.weightKg())
                .vehicleType();
        Lead lead = new Lead(customerId, request.cityId(), pickupAddress, dropAddress,
                request.moveDate(), request.volumeCft(), request.weightKg(), vehicleType, key);
        try {
            return leadMapper.toResponse(leadRepository.saveAndFlush(lead));
        } catch (DataIntegrityViolationException ex) {
            if (isIdempotencyConstraintViolation(ex)) {
                throw new IdempotencyKeyReusedException();
            }
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeadResponse> listByCustomer(Long customerId) {
        return leadMapper.toResponses(leadRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public LeadResponse getByCustomer(Long customerId, Long leadId) {
        return leadRepository.findByIdAndCustomerId(leadId, customerId)
                .map(leadMapper::toResponse)
                .orElseThrow(() -> new LeadNotFoundException(leadId));
    }

    private String normalizeKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.trim().length() > 100) {
            throw new InvalidIdempotencyKeyException();
        }
        return idempotencyKey.trim();
    }

    private boolean isIdempotencyConstraintViolation(DataIntegrityViolationException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation) {
                if ("uq_leads_customer_idem".equals(violation.getConstraintName())) {
                    return true;
                }
            }
            cause = cause.getCause();
        }
        return false;
    }
}
