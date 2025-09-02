package com.parinaama.platform.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parinaama.common.response.PagedResponse;
import com.parinaama.entities.servicetemplate.Policy;
import com.parinaama.platform.dto.PolicyDto;
import com.parinaama.platform.dto.PolicyRequest;
import com.parinaama.platform.repository.PolicyRepository;
import com.parinaama.platform.service.PolicyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Policy Service Implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PolicyDto> getAllPolicies(String search, String policyType, Boolean enabled, Pageable pageable) {
        log.info("Getting all policies with search: {}, type: {}, enabled: {}", search, policyType, enabled);
        
        Page<Policy> policiesPage = policyRepository.findPoliciesWithFilters(search, policyType, enabled, pageable);
        
        List<PolicyDto> policyDtos = policiesPage.getContent().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return PagedResponse.<PolicyDto>builder()
                .content(policyDtos)
                .page(policiesPage.getNumber())
                .size(policiesPage.getSize())
                .totalElements(policiesPage.getTotalElements())
                .totalPages(policiesPage.getTotalPages())
                .first(policiesPage.isFirst())
                .last(policiesPage.isLast())
                .empty(policiesPage.isEmpty())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyDto getPolicyById(UUID id) {
        log.info("Getting policy with ID: {}", id);
        
        Policy policy = policyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with ID: " + id));
                
        return convertToDto(policy);
    }

    @Override
    public PolicyDto createPolicy(PolicyRequest request) {
        log.info("Creating policy with name: {}", request.getName());
        
        // Validate policy name uniqueness
        if (policyRepository.existsByNameAndIsDeletedFalse(request.getName())) {
            throw new RuntimeException("Policy with name '" + request.getName() + "' already exists");
        }
        
        // Validate policy type
        Policy.PolicyType policyType;
        try {
            policyType = Policy.PolicyType.valueOf(request.getPolicyType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid policy type: " + request.getPolicyType() + 
                    ". Must be CANCELLATION or FULFILLMENT");
        }
        
        Policy policy = Policy.builder()
                .type(policyType)
                .name(request.getName())
                .description(request.getDescription())
                .templateVersion(request.getTemplateVersion() != null ? request.getTemplateVersion() : "1.0.0")
                .build();
                
        // Set status after building since it has @Builder.Default
        policy.setStatus(request.getEnabled() != null && !request.getEnabled() ? "INACTIVE" : "ACTIVE");
                
        // Set configuration based on type (now optional due to relaxed validation)
        if (policyType == Policy.PolicyType.CANCELLATION && request.getCancellation() != null) {
            try {
                Policy.CancellationConfig cancellationConfig = objectMapper.convertValue(
                        request.getCancellation(), Policy.CancellationConfig.class);
                policy.setCancellation(cancellationConfig);
            } catch (IllegalArgumentException e) {
                log.error("Error parsing cancellation configuration", e);
                throw new RuntimeException("Invalid cancellation configuration: " + e.getMessage());
            }
        }
        
        if (policyType == Policy.PolicyType.FULFILLMENT && request.getFulfillment() != null) {
            try {
                Policy.FulfillmentConfig fulfillmentConfig = objectMapper.convertValue(
                        request.getFulfillment(), Policy.FulfillmentConfig.class);
                policy.setFulfillment(fulfillmentConfig);
            } catch (IllegalArgumentException e) {
                log.error("Error parsing fulfillment configuration", e);
                throw new RuntimeException("Invalid fulfillment configuration: " + e.getMessage());
            }
        }
        
        // Validate policy
        if (!policy.isValid()) {
            throw new RuntimeException("Policy validation failed. Please check the configuration.");
        }
        
        Policy savedPolicy = policyRepository.save(policy);
        log.info("Policy created successfully with ID: {}", savedPolicy.getId());
        
        return convertToDto(savedPolicy);
    }

    @Override
    public PolicyDto updatePolicy(UUID id, PolicyRequest request) {
        log.info("Updating policy with ID: {}", id);
        
        Policy existingPolicy = policyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with ID: " + id));
                
        // Check if name is being changed and if new name already exists
        if (!existingPolicy.getName().equals(request.getName()) && 
            policyRepository.existsByNameAndIsDeletedFalse(request.getName())) {
            throw new RuntimeException("Policy with name '" + request.getName() + "' already exists");
        }
        
        // Validate policy type
        Policy.PolicyType policyType;
        try {
            policyType = Policy.PolicyType.valueOf(request.getPolicyType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid policy type: " + request.getPolicyType() + 
                    ". Must be CANCELLATION or FULFILLMENT");
        }
        
        // Update basic fields
        existingPolicy.setType(policyType);
        existingPolicy.setName(request.getName());
        existingPolicy.setDescription(request.getDescription());
        existingPolicy.setStatus(request.getEnabled() != null && !request.getEnabled() ? "INACTIVE" : "ACTIVE");
        existingPolicy.setTemplateVersion(request.getTemplateVersion() != null ? 
                request.getTemplateVersion() : existingPolicy.getTemplateVersion());
        
        // Update configuration based on type
        if (policyType == Policy.PolicyType.CANCELLATION) {
            existingPolicy.setFulfillment(null); // Clear fulfillment config
            if (request.getCancellation() != null) {
                try {
                    Policy.CancellationConfig cancellationConfig = objectMapper.convertValue(
                            request.getCancellation(), Policy.CancellationConfig.class);
                    existingPolicy.setCancellation(cancellationConfig);
                } catch (IllegalArgumentException e) {
                    log.error("Error parsing cancellation configuration", e);
                    throw new RuntimeException("Invalid cancellation configuration: " + e.getMessage());
                }
            }
        }
        
        if (policyType == Policy.PolicyType.FULFILLMENT) {
            existingPolicy.setCancellation(null); // Clear cancellation config
            if (request.getFulfillment() != null) {
                try {
                    Policy.FulfillmentConfig fulfillmentConfig = objectMapper.convertValue(
                            request.getFulfillment(), Policy.FulfillmentConfig.class);
                    existingPolicy.setFulfillment(fulfillmentConfig);
                } catch (IllegalArgumentException e) {
                    log.error("Error parsing fulfillment configuration", e);
                    throw new RuntimeException("Invalid fulfillment configuration: " + e.getMessage());
                }
            }
        }
        
        // Validate policy
        if (!existingPolicy.isValid()) {
            throw new RuntimeException("Policy validation failed. Please check the configuration.");
        }
        
        Policy savedPolicy = policyRepository.save(existingPolicy);
        log.info("Policy updated successfully with ID: {}", savedPolicy.getId());
        
        return convertToDto(savedPolicy);
    }

    @Override
    public void deletePolicy(UUID id) {
        log.info("Deleting policy with ID: {}", id);
        
        Policy policy = policyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with ID: " + id));
                
        policy.setIsDeleted(true);
        policyRepository.save(policy);
        
        log.info("Policy soft deleted successfully with ID: {}", id);
    }

    @Override
    public PolicyDto togglePolicyStatus(UUID id, Boolean enabled) {
        log.info("Toggling policy status for ID: {} to enabled: {}", id, enabled);
        
        Policy policy = policyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with ID: " + id));
                
        policy.setStatus(enabled ? "ACTIVE" : "INACTIVE");
        Policy savedPolicy = policyRepository.save(policy);
        
        log.info("Policy status updated successfully for ID: {}", id);
        return convertToDto(savedPolicy);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDto> getEnabledPoliciesByType(String policyType) {
        log.info("Getting enabled policies by type: {}", policyType);
        
        Policy.PolicyType type;
        try {
            type = Policy.PolicyType.valueOf(policyType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid policy type: " + policyType);
        }
        
        List<Policy> policies = policyRepository.findByTypeAndEnabledAndIsDeletedFalseOrderByNameAsc(type, true);
        
        return policies.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Object[] getPolicyStatistics() {
        log.info("Getting policy statistics");
        return policyRepository.getPolicyStatistics();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return policyRepository.existsByNameAndIsDeletedFalse(name);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameExcludingId(String name, UUID excludeId) {
        return policyRepository.findByIdAndIsDeletedFalse(excludeId)
                .map(policy -> !policy.getName().equals(name) && existsByName(name))
                .orElse(false);
    }

    /**
     * Convert Policy entity to PolicyDto
     */
    private PolicyDto convertToDto(Policy policy) {
        Policy.PolicySummary summary = policy.getSummary();
        
        return PolicyDto.builder()
                .id(policy.getId())
                .type(policy.getType().name().toLowerCase())
                .name(policy.getName())
                .description(policy.getDescription())
                .enabled("ACTIVE".equals(policy.getStatus()))
                .templateVersion(policy.getTemplateVersion())
                .cancellation(policy.getCancellation())
                .fulfillment(policy.getFulfillment())
                .createdAt(policy.getCreatedAt())
                .updatedAt(policy.getUpdatedAt())
                .createdBy(policy.getCreatedBy())
                .updatedBy(policy.getUpdatedBy())
                .rulesCount(summary.getRulesCount())
                .noShowRefund(summary.getNoShowRefund())
                .processingDays(summary.getProcessingDays())
                .requiresConfirmation(summary.getRequiresConfirmation())
                .autoCompleteHours(summary.getAutoCompleteHours())
                .paymentRelease(summary.getPaymentRelease())
                .qualityAssurance(summary.getQualityAssurance())
                .build();
    }
}