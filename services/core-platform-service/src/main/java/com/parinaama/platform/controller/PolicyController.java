package com.parinaama.platform.controller;

import com.parinaama.common.response.ApiResponse;
import com.parinaama.common.response.PagedResponse;
import com.parinaama.platform.dto.PolicyDto;
import com.parinaama.platform.dto.PolicyRequest;
import com.parinaama.platform.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Policy Management Controller
 * Handles CRUD operations for policies (cancellation and fulfillment)
 */
@RestController
@RequestMapping("/api/v1/policies")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Policies", description = "Policy management operations")
public class PolicyController {

    private final PolicyService policyService;

    @GetMapping("/test")
    @Operation(summary = "Test endpoint", description = "Simple test endpoint")
    public ResponseEntity<ApiResponse<String>> testEndpoint() {
        log.info("Policy test endpoint called");
        return ResponseEntity.ok(ApiResponse.success("Policy Service is running!"));
    }

    @GetMapping("/debug-auth")
    @Operation(summary = "Debug authentication", description = "Debug endpoint to check authentication state")
    public ResponseEntity<ApiResponse<String>> debugAuth() {
        org.springframework.security.core.Authentication auth = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null) {
            log.warn("No authentication found in SecurityContext");
            return ResponseEntity.ok(ApiResponse.success("No authentication found"));
        }
        
        log.info("Authentication found: name={}, authorities={}, isAuthenticated={}", 
            auth.getName(), auth.getAuthorities(), auth.isAuthenticated());
        
        return ResponseEntity.ok(ApiResponse.success("Auth: " + auth.getName() + " with authorities: " + auth.getAuthorities()));
    }

    @GetMapping
    @Operation(summary = "Get all policies", description = "Retrieve paginated list of policies with filtering")
    public ResponseEntity<ApiResponse<PagedResponse<PolicyDto>>> getAllPolicies(
            @Parameter(description = "Search query for policy name or description")
            @RequestParam(required = false) String search,
            
            @Parameter(description = "Filter by policy type (CANCELLATION or FULFILLMENT)")
            @RequestParam(required = false) String policyType,
            
            @Parameter(description = "Filter by enabled status")
            @RequestParam(required = false) Boolean enabled,
            
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) 
            Pageable pageable) {
        
        log.info("Getting policies with search: {}, type: {}, enabled: {}", search, policyType, enabled);
        
        PagedResponse<PolicyDto> policies = policyService.getAllPolicies(search, policyType, enabled, pageable);
        return ResponseEntity.ok(ApiResponse.success(policies));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get policy by ID", description = "Retrieve a specific policy with all details")
    public ResponseEntity<ApiResponse<PolicyDto>> getPolicyById(
            @Parameter(description = "Policy ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Getting policy with ID: {}", id);
        
        PolicyDto policy = policyService.getPolicyById(id);
        return ResponseEntity.ok(ApiResponse.success(policy));
    }

    @PostMapping
    @Operation(summary = "Create new policy", description = "Create a new policy with cancellation or fulfillment configuration")
    public ResponseEntity<ApiResponse<PolicyDto>> createPolicy(
            @Valid @RequestBody PolicyRequest request) {
        
        log.info("Creating new policy: {} of type: {}", request.getName(), request.getPolicyType());
        
        PolicyDto policy = policyService.createPolicy(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(policy, "Policy created successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update policy", description = "Update an existing policy")
    public ResponseEntity<ApiResponse<PolicyDto>> updatePolicy(
            @Parameter(description = "Policy ID", required = true)
            @PathVariable UUID id,
            
            @Valid @RequestBody PolicyRequest request) {
        
        log.info("Updating policy with ID: {}", id);
        
        PolicyDto policy = policyService.updatePolicy(id, request);
        return ResponseEntity.ok(ApiResponse.success(policy, "Policy updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete policy", description = "Soft delete a policy")
    public ResponseEntity<ApiResponse<Void>> deletePolicy(
            @Parameter(description = "Policy ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Deleting policy with ID: {}", id);
        
        policyService.deletePolicy(id);
        return ResponseEntity.ok(ApiResponse.success("Policy deleted successfully"));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Toggle policy status", description = "Enable or disable a policy")
    public ResponseEntity<ApiResponse<PolicyDto>> togglePolicyStatus(
            @Parameter(description = "Policy ID", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "Enabled status", required = true)
            @RequestParam Boolean enabled) {
        
        log.info("Toggling policy status for ID: {} to enabled: {}", id, enabled);
        
        PolicyDto policy = policyService.togglePolicyStatus(id, enabled);
        return ResponseEntity.ok(ApiResponse.success(policy, "Policy status updated successfully"));
    }

    @GetMapping("/type/{policyType}/enabled")
    @Operation(summary = "Get enabled policies by type", description = "Retrieve all enabled policies of a specific type")
    public ResponseEntity<ApiResponse<List<PolicyDto>>> getEnabledPoliciesByType(
            @Parameter(description = "Policy type (CANCELLATION or FULFILLMENT)", required = true)
            @PathVariable String policyType) {
        
        log.info("Getting enabled policies by type: {}", policyType);
        
        List<PolicyDto> policies = policyService.getEnabledPoliciesByType(policyType);
        return ResponseEntity.ok(ApiResponse.success(policies));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get policy statistics", description = "Retrieve statistics about policies")
    public ResponseEntity<ApiResponse<Object[]>> getPolicyStatistics() {
        
        log.info("Getting policy statistics");
        
        Object[] statistics = policyService.getPolicyStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    @GetMapping("/exists")
    @Operation(summary = "Check policy name existence", description = "Check if a policy name already exists")
    public ResponseEntity<ApiResponse<Boolean>> checkPolicyNameExists(
            @Parameter(description = "Policy name to check", required = true)
            @RequestParam String name) {
        
        log.info("Checking if policy name exists: {}", name);
        
        boolean exists = policyService.existsByName(name);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }

    @GetMapping("/exists/{id}")
    @Operation(summary = "Check policy name existence excluding ID", description = "Check if a policy name exists excluding a specific policy ID")
    public ResponseEntity<ApiResponse<Boolean>> checkPolicyNameExistsExcludingId(
            @Parameter(description = "Policy ID to exclude", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "Policy name to check", required = true)
            @RequestParam String name) {
        
        log.info("Checking if policy name exists excluding ID {}: {}", id, name);
        
        boolean exists = policyService.existsByNameExcludingId(name, id);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }
}