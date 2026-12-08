package com.mulashift.lead.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mulashift.lead.entity.Lead;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    Optional<Lead> findByCustomerIdAndIdempotencyKey(Long customerId, String idempotencyKey);

    List<Lead> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);

    Optional<Lead> findByIdAndCustomerId(Long id, Long customerId);
}
