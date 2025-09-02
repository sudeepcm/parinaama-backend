package com.parinaama.platform.service;

import com.parinaama.common.response.PagedResponse;
import com.parinaama.platform.dto.PolicyDto;
import com.parinaama.platform.dto.PolicyRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Policy Service Interface
 */
public interface PolicyService {

    /**
     * Get all policies with filtering and pagination
     */
    PagedResponse<PolicyDto> getAllPolicies(
            String search, 
            String policyType, 
            Boolean enabled, 
            Pageable pageable);

    /**
     * Get policy by ID
     */
    PolicyDto getPolicyById(UUID id);

    /**
     * Create new policy
     */
    PolicyDto createPolicy(PolicyRequest request);

    /**
     * Update existing policy
     */
    PolicyDto updatePolicy(UUID id, PolicyRequest request);

    /**
     * Delete policy (soft delete)
     */
    void deletePolicy(UUID id);

    /**
     * Enable/disable policy
     */
    PolicyDto togglePolicyStatus(UUID id, Boolean enabled);

    /**
     * Get enabled policies by type
     */
    List<PolicyDto> getEnabledPoliciesByType(String policyType);

    /**
     * Get policy statistics
     */
    Object[] getPolicyStatistics();

    /**
     * Check if policy name exists (for validation)
     */
    boolean existsByName(String name);

    /**
     * Check if policy name exists excluding current policy (for updates)
     */
    boolean existsByNameExcludingId(String name, UUID excludeId);
}