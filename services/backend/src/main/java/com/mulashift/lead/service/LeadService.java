package com.mulashift.lead.service;

import java.util.List;

import com.mulashift.lead.dto.CreateLeadRequest;
import com.mulashift.lead.dto.LeadResponse;

public interface LeadService {

    LeadResponse create(Long customerId, String idempotencyKey, CreateLeadRequest request);

    List<LeadResponse> listByCustomer(Long customerId);

    LeadResponse getByCustomer(Long customerId, Long leadId);
}
