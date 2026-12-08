package com.mulashift.lead.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.mulashift.lead.dto.LeadResponse;
import com.mulashift.lead.entity.Lead;

@Component
public class LeadMapper {

    public LeadResponse toResponse(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getCityId(),
                lead.getPickupAddress(),
                lead.getDropAddress(),
                lead.getMoveDate(),
                lead.getVolumeCft(),
                lead.getWeightKg(),
                lead.getStatus(),
                lead.getRequiredVehicleType(),
                lead.getCreatedAt());
    }

    public List<LeadResponse> toResponses(List<Lead> leads) {
        return leads.stream().map(this::toResponse).toList();
    }
}
