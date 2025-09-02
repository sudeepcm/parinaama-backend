package com.parinaama.platform.controller;

import com.parinaama.common.response.ApiResponse;
import com.parinaama.common.response.PagedResponse;
import com.parinaama.platform.service.TemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Template Controller - Comprehensive API for all Service Template entities
 * Integrates with TemplateServiceImpl for all 38 service methods
 * Matches AdminUI TemplateService API calls exactly
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Template Management", description = "Complete API for managing service templates and all related entities")
public class TemplateController {

    private final TemplateService templateService;

    // ==================== SERVICE TEMPLATE ENDPOINTS ====================

    @Operation(summary = "Get all service templates", 
              description = "Retrieve paginated list of service templates with filtering options")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Templates retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/templates")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getTemplates(
            @Parameter(description = "Search term for template name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by template status") @RequestParam(required = false) String status,
            @Parameter(description = "Filter by template version") @RequestParam(required = false) String version,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
        
        log.info("Getting service templates: search={}, status={}, version={}", search, status, version);
        
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<Map<String, Object>> response = templateService.getTemplates(search, status, version, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get template stats", 
              description = "Get basic statistics for templates (alias for statistics endpoint)")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/templates/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTemplateStats() {
        log.info("Getting template stats (alias for statistics)");
        
        Map<String, Object> statistics = templateService.getTemplateStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    @Operation(summary = "Get service template by ID", 
              description = "Retrieve a specific service template with all its components")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Template found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/templates/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID id) {
        log.info("Getting service template: {}", id);
        
        Map<String, Object> template = templateService.getTemplate(id);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    @Operation(summary = "Create new service template", 
              description = "Create a new service template with the provided data")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Template created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid template data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Template name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/templates")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createTemplate(
            @Parameter(description = "Template data") @Valid @RequestBody Map<String, Object> templateData) {
        log.info("Creating service template: {}", templateData.get("name"));
        
        Map<String, Object> createdTemplate = templateService.createTemplate(templateData);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdTemplate));
    }

    @Operation(summary = "Update service template", 
              description = "Update an existing service template")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Template updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid template data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Template name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/templates/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID id, 
            @Parameter(description = "Updated template data") @Valid @RequestBody Map<String, Object> templateData) {
        log.info("Updating service template: {}", id);
        
        Map<String, Object> updatedTemplate = templateService.updateTemplate(id, templateData);
        return ResponseEntity.ok(ApiResponse.success(updatedTemplate));
    }

    @Operation(summary = "Delete service template", 
              description = "Soft delete a service template")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Template deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/templates/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID id) {
        log.info("Deleting service template: {}", id);
        
        Map<String, Object> result = templateService.deleteTemplate(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Clone service template", 
              description = "Create a copy of an existing service template with a new name")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Template cloned successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Original template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "New template name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/templates/{id}/clone")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cloneTemplate(
            @Parameter(description = "Original template ID") @PathVariable UUID id,
            @Parameter(description = "New template name") @RequestParam(required = false) String newName) {
        log.info("Cloning service template: {} with new name: {}", id, newName);
        
        Map<String, Object> clonedTemplate = templateService.cloneTemplate(id, newName);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(clonedTemplate));
    }

    @Operation(summary = "Get template analytics", 
              description = "Get comprehensive analytics data for all templates")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Analytics retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/templates/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTemplateAnalytics() {
        log.info("Getting template analytics");
        
        Map<String, Object> analytics = templateService.getTemplateAnalytics();
        return ResponseEntity.ok(ApiResponse.success(analytics));
    }


    // ==================== SERVICE PROPERTIES ENDPOINTS ====================

    @Operation(summary = "Get all service properties", 
              description = "Retrieve paginated list of service properties with filtering options")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Service properties retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/service-properties")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getServiceProperties(
            @Parameter(description = "Search term for property name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by property type") @RequestParam(required = false) String type,
            @Parameter(description = "Filter by property category") @RequestParam(required = false) String category,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
        
        log.info("Getting service properties: search={}, type={}, category={}", search, type, category);
        
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<Map<String, Object>> response = templateService.getServiceProperties(search, type, category, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get service property by ID", 
              description = "Retrieve a specific service property by its ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Service property found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Service property not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/service-properties/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getServiceProperty(
            @Parameter(description = "Service property ID") @PathVariable UUID id) {
        log.info("Getting service property: {}", id);
        
        Map<String, Object> property = templateService.getServiceProperty(id);
        return ResponseEntity.ok(ApiResponse.success(property));
    }

    @Operation(summary = "Create new service property", 
              description = "Create a new service property with the provided data")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Service property created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid property data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Property name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/service-properties")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createServiceProperty(
            @Parameter(description = "Service property data") @Valid @RequestBody Map<String, Object> propertyData) {
        log.info("Creating service property: {}", propertyData.get("name"));
        
        Map<String, Object> createdProperty = templateService.createServiceProperty(propertyData);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdProperty));
    }

    @Operation(summary = "Update service property", 
              description = "Update an existing service property")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Service property updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid property data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Service property not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Property name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/service-properties/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateServiceProperty(
            @Parameter(description = "Service property ID") @PathVariable UUID id,
            @Parameter(description = "Updated property data") @Valid @RequestBody Map<String, Object> propertyData) {
        log.info("Updating service property: {}", id);
        
        Map<String, Object> updatedProperty = templateService.updateServiceProperty(id, propertyData);
        return ResponseEntity.ok(ApiResponse.success(updatedProperty));
    }

    @Operation(summary = "Delete service property", 
              description = "Soft delete a service property")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Service property deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Service property not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/service-properties/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteServiceProperty(
            @Parameter(description = "Service property ID") @PathVariable UUID id) {
        log.info("Deleting service property: {}", id);
        
        Map<String, Object> result = templateService.deleteServiceProperty(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Get property templates", 
              description = "Get property templates by category for template creation")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Property templates retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/service-properties/templates")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPropertyTemplates(
            @Parameter(description = "Filter by property category") @RequestParam(required = false) String category) {
        log.info("Getting property templates for category: {}", category);
        
        List<Map<String, Object>> templates = templateService.getPropertyTemplates(category);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @Operation(summary = "Clone service property", 
              description = "Create a copy of an existing service property with a new name")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Service property cloned successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Original property not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "New property name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/service-properties/{id}/clone")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cloneServiceProperty(
            @Parameter(description = "Original property ID") @PathVariable UUID id,
            @Parameter(description = "New property name") @RequestParam(required = false) String newName) {
        log.info("Cloning service property: {} with new name: {}", id, newName);
        
        Map<String, Object> clonedProperty = templateService.cloneServiceProperty(id, newName);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(clonedProperty));
    }

    // ==================== DYNAMIC FIELDS ENDPOINTS ====================

    @Operation(summary = "Get all dynamic fields", 
              description = "Retrieve paginated list of dynamic fields with filtering options")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dynamic fields retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/dynamic-fields")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getDynamicFields(
            @Parameter(description = "Search term for field name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by field type") @RequestParam(required = false) String type,
            @Parameter(description = "Filter by group ID") @RequestParam(required = false) String groupId,
            @Parameter(description = "Filter by required fields") @RequestParam(required = false) Boolean required,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
        
        log.info("Getting dynamic fields: search={}, type={}, groupId={}, required={}", search, type, groupId, required);
        
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<Map<String, Object>> response = templateService.getDynamicFields(search, type, groupId, required, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get dynamic field by ID", 
              description = "Retrieve a specific dynamic field by its ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dynamic field found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Dynamic field not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/dynamic-fields/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDynamicField(
            @Parameter(description = "Dynamic field ID") @PathVariable UUID id) {
        log.info("Getting dynamic field: {}", id);
        
        Map<String, Object> field = templateService.getDynamicField(id);
        return ResponseEntity.ok(ApiResponse.success(field));
    }

    @Operation(summary = "Create new dynamic field", 
              description = "Create a new dynamic field with the provided data")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Dynamic field created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid field data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Field name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/dynamic-fields")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createDynamicField(
            @Parameter(description = "Dynamic field data") @Valid @RequestBody Map<String, Object> fieldData) {
        log.info("Creating dynamic field: {}", fieldData.get("name"));
        
        Map<String, Object> createdField = templateService.createDynamicField(fieldData);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdField));
    }

    @Operation(summary = "Update dynamic field", 
              description = "Update an existing dynamic field")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dynamic field updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid field data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Dynamic field not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Field name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/dynamic-fields/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateDynamicField(
            @Parameter(description = "Dynamic field ID") @PathVariable UUID id,
            @Parameter(description = "Updated field data") @Valid @RequestBody Map<String, Object> fieldData) {
        log.info("Updating dynamic field: {}", id);
        
        Map<String, Object> updatedField = templateService.updateDynamicField(id, fieldData);
        return ResponseEntity.ok(ApiResponse.success(updatedField));
    }

    @Operation(summary = "Delete dynamic field", 
              description = "Soft delete a dynamic field")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dynamic field deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Dynamic field not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/dynamic-fields/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteDynamicField(
            @Parameter(description = "Dynamic field ID") @PathVariable UUID id) {
        log.info("Deleting dynamic field: {}", id);
        
        Map<String, Object> result = templateService.deleteDynamicField(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== BOOKING UNITS ENDPOINTS ====================

    @Operation(summary = "Get all booking units", 
              description = "Retrieve paginated list of booking units with filtering options")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Booking units retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/booking-units")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getBookingUnits(
            @Parameter(description = "Search term for unit name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by unit type") @RequestParam(required = false) String unitType,
            @Parameter(description = "Filter by unit status") @RequestParam(required = false) String status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
        
        log.info("Getting booking units: search={}, unitType={}, status={}", search, unitType, status);
        
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<Map<String, Object>> response = templateService.getBookingUnits(search, unitType, status, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get booking unit by ID", 
              description = "Retrieve a specific booking unit by its ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Booking unit found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Booking unit not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/booking-units/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBookingUnit(
            @Parameter(description = "Booking unit ID") @PathVariable UUID id) {
        log.info("Getting booking unit: {}", id);
        
        Map<String, Object> unit = templateService.getBookingUnit(id);
        return ResponseEntity.ok(ApiResponse.success(unit));
    }

    @Operation(summary = "Create new booking unit", 
              description = "Create a new booking unit with the provided data")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Booking unit created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid unit data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Unit name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/booking-units")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createBookingUnit(
            @Parameter(description = "Booking unit data") @Valid @RequestBody Map<String, Object> unitData) {
        log.info("Creating booking unit: {}", unitData.get("name"));
        
        Map<String, Object> createdUnit = templateService.createBookingUnit(unitData);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdUnit));
    }

    @Operation(summary = "Update booking unit", 
              description = "Update an existing booking unit")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Booking unit updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid unit data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Booking unit not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Unit name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/booking-units/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateBookingUnit(
            @Parameter(description = "Booking unit ID") @PathVariable UUID id,
            @Parameter(description = "Updated unit data") @Valid @RequestBody Map<String, Object> unitData) {
        log.info("Updating booking unit: {}", id);
        
        Map<String, Object> updatedUnit = templateService.updateBookingUnit(id, unitData);
        return ResponseEntity.ok(ApiResponse.success(updatedUnit));
    }

    @Operation(summary = "Delete booking unit", 
              description = "Soft delete a booking unit")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Booking unit deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Booking unit not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/booking-units/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteBookingUnit(
            @Parameter(description = "Booking unit ID") @PathVariable UUID id) {
        log.info("Deleting booking unit: {}", id);
        
        Map<String, Object> result = templateService.deleteBookingUnit(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== POLICIES ENDPOINTS ====================
    // NOTE: Policy endpoints are now handled by dedicated PolicyController (/api/v1/policies)
    // These methods are removed to avoid conflicting endpoint mappings

    // ==================== DOCUMENT REQUIREMENTS ENDPOINTS ====================

    @Operation(summary = "Get all document requirements", 
              description = "Retrieve paginated list of document requirements with filtering options")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Document requirements retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/document-requirements")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getDocumentRequirements(
            @Parameter(description = "Search term for document name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by document type") @RequestParam(required = false) String documentType,
            @Parameter(description = "Filter by required documents") @RequestParam(required = false) Boolean required,
            @Parameter(description = "Filter by document category") @RequestParam(required = false) String category,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
        
        log.info("Getting document requirements: search={}, documentType={}, required={}, category={}", search, documentType, required, category);
        
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<Map<String, Object>> response = templateService.getDocumentRequirements(search, documentType, required, category, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get document requirement by ID", 
              description = "Retrieve a specific document requirement by its ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Document requirement found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document requirement not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/document-requirements/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDocumentRequirement(
            @Parameter(description = "Document requirement ID") @PathVariable UUID id) {
        log.info("Getting document requirement: {}", id);
        
        Map<String, Object> document = templateService.getDocumentRequirement(id);
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @Operation(summary = "Create new document requirement", 
              description = "Create a new document requirement with the provided data")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Document requirement created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid document data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Document name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/document-requirements")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createDocumentRequirement(
            @Parameter(description = "Document requirement data") @Valid @RequestBody Map<String, Object> docData) {
        log.info("Creating document requirement: {}", docData.get("name"));
        
        Map<String, Object> createdDocument = templateService.createDocumentRequirement(docData);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdDocument));
    }

    @Operation(summary = "Update document requirement", 
              description = "Update an existing document requirement")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Document requirement updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid document data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document requirement not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Document name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/document-requirements/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateDocumentRequirement(
            @Parameter(description = "Document requirement ID") @PathVariable UUID id,
            @Parameter(description = "Updated document data") @Valid @RequestBody Map<String, Object> docData) {
        log.info("Updating document requirement: {}", id);
        
        Map<String, Object> updatedDocument = templateService.updateDocumentRequirement(id, docData);
        return ResponseEntity.ok(ApiResponse.success(updatedDocument));
    }

    @Operation(summary = "Delete document requirement", 
              description = "Soft delete a document requirement")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Document requirement deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document requirement not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/document-requirements/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteDocumentRequirement(
            @Parameter(description = "Document requirement ID") @PathVariable UUID id) {
        log.info("Deleting document requirement: {}", id);
        
        Map<String, Object> result = templateService.deleteDocumentRequirement(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== CONSENT LETTER TEMPLATES ENDPOINTS ====================

    @Operation(summary = "Get all consent letter templates", 
              description = "Retrieve paginated list of consent letter templates with filtering options")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Consent letter templates retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/consent-letter-templates")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getConsentLetterTemplates(
            @Parameter(description = "Search term for template name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by template type") @RequestParam(required = false) String templateType,
            @Parameter(description = "Filter by language") @RequestParam(required = false) String language,
            @Parameter(description = "Filter by template status") @RequestParam(required = false) String status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "20") int size) {
        
        log.info("Getting consent letter templates: search={}, templateType={}, language={}, status={}", search, templateType, language, status);
        
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<Map<String, Object>> response = templateService.getConsentLetterTemplates(search, templateType, language, status, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get consent letter template by ID", 
              description = "Retrieve a specific consent letter template by its ID")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Consent letter template found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Consent letter template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/consent-letter-templates/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConsentLetterTemplate(
            @Parameter(description = "Consent letter template ID") @PathVariable UUID id) {
        log.info("Getting consent letter template: {}", id);
        
        Map<String, Object> template = templateService.getConsentLetterTemplate(id);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    @Operation(summary = "Create new consent letter template", 
              description = "Create a new consent letter template with the provided data")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Consent letter template created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid template data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Template name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/consent-letter-templates")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createConsentLetterTemplate(
            @Parameter(description = "Consent letter template data") @Valid @RequestBody Map<String, Object> templateData) {
        log.info("Creating consent letter template: {}", templateData.get("name"));
        
        Map<String, Object> createdTemplate = templateService.createConsentLetterTemplate(templateData);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdTemplate));
    }

    @Operation(summary = "Update consent letter template", 
              description = "Update an existing consent letter template")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Consent letter template updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid template data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Consent letter template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Template name already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/consent-letter-templates/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateConsentLetterTemplate(
            @Parameter(description = "Consent letter template ID") @PathVariable UUID id,
            @Parameter(description = "Updated template data") @Valid @RequestBody Map<String, Object> templateData) {
        log.info("Updating consent letter template: {}", id);
        
        Map<String, Object> updatedTemplate = templateService.updateConsentLetterTemplate(id, templateData);
        return ResponseEntity.ok(ApiResponse.success(updatedTemplate));
    }

    @Operation(summary = "Delete consent letter template", 
              description = "Soft delete a consent letter template")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Consent letter template deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Consent letter template not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/consent-letter-templates/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteConsentLetterTemplate(
            @Parameter(description = "Consent letter template ID") @PathVariable UUID id) {
        log.info("Deleting consent letter template: {}", id);
        
        Map<String, Object> result = templateService.deleteConsentLetterTemplate(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}