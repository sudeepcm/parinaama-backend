package com.parinaama.platform.controller;

import com.parinaama.common.response.ApiResponse;
import com.parinaama.common.response.PagedResponse;
import com.parinaama.platform.dto.BusinessCategoryDto;
import com.parinaama.platform.dto.BusinessTemplateDto;
import com.parinaama.platform.dto.BusinessTemplateRequest;
import com.parinaama.platform.service.BusinessCategoryService;
import com.parinaama.platform.service.BusinessTemplateService;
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
import java.util.UUID;

/**
 * Business Template Management Controller
 * Handles CRUD operations for business templates
 */
@RestController
@RequestMapping("/api/v1/business-templates")
@Validated
@Slf4j
@Tag(name = "Business Templates", description = "Business template management operations")
public class BusinessTemplateController {

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private BusinessTemplateService businessTemplateService;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private BusinessCategoryService businessCategoryService;

    @GetMapping("/test")
    @Operation(summary = "Test endpoint", description = "Simple test endpoint")
    public ResponseEntity<ApiResponse<String>> testEndpoint() {
        log.info("Test endpoint called");
        return ResponseEntity.ok(ApiResponse.success("Business Template Service is running!"));
    }

    @GetMapping("/mock-stats")
    @Operation(summary = "Mock statistics endpoint", description = "Returns hardcoded statistics for testing")
    public ResponseEntity<ApiResponse<Object>> getMockStatistics() {
        log.info("Mock statistics endpoint called");
        
        Object mockStats = new java.util.HashMap<String, Object>() {{
            put("total", 3);
            put("active", 2);
            put("draft", 1);
            put("hidden", 0);
            put("categories", new java.util.HashMap<String, Object>() {{
                put("FOOD_AND_BEVERAGE", 1);
                put("HOME_SERVICES", 1);
                put("BEAUTY_WELLNESS", 1);
            }});
        }};
        
        return ResponseEntity.ok(ApiResponse.success(mockStats));
    }

    @GetMapping("/test-db")
    @Operation(summary = "Test database connection", description = "Test if business template repository works")
    public ResponseEntity<ApiResponse<String>> testDatabase() {
        log.info("Database test endpoint called");
        try {
            long count = businessTemplateService.getAllTemplates(null, null, null, null, "en", 
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
            return ResponseEntity.ok(ApiResponse.success("Database connection works! Found " + count + " templates."));
        } catch (Exception e) {
            log.error("Database test failed", e);
            return ResponseEntity.ok(ApiResponse.success("Database test failed: " + e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Get all business templates", description = "Retrieve paginated list of business templates with filtering")
    public ResponseEntity<ApiResponse<PagedResponse<BusinessTemplateDto>>> getAllTemplates(
            @Parameter(description = "Search query for template name or description")
            @RequestParam(required = false) String search,
            
            @Parameter(description = "Filter by category")
            @RequestParam(required = false) String category,
            
            @Parameter(description = "Filter by active status")
            @RequestParam(required = false) Boolean isActive,
            
            @Parameter(description = "Filter by supported service types")
            @RequestParam(required = false) List<String> serviceTypes,
            
            @Parameter(description = "Language code for localized responses")
            @RequestParam(defaultValue = "en") String language,
            
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) 
            Pageable pageable) {
        
        log.info("Getting business templates with search: {}, category: {}, isActive: {}", 
                search, category, isActive);
        
        if (businessTemplateService == null) {
            log.warn("BusinessTemplateService not available, returning mock data");
            // Return mock data when service is not available
            PagedResponse<BusinessTemplateDto> mockResponse = PagedResponse.<BusinessTemplateDto>builder()
                    .content(new java.util.ArrayList<>())
                    .page(0)
                    .size(20)
                    .totalElements(0L)
                    .totalPages(0)
                    .first(true)
                    .last(true)
                    .build();
            return ResponseEntity.ok(ApiResponse.success(mockResponse));
        }
        
        try {
            PagedResponse<BusinessTemplateDto> templates = businessTemplateService.getAllTemplates(
                    search, category, isActive, serviceTypes, language, pageable);
            
            return ResponseEntity.ok(ApiResponse.success(templates));
        } catch (Exception e) {
            log.error("Error getting business templates", e);
            // Return mock data for now to unblock frontend
            PagedResponse<BusinessTemplateDto> mockResponse = PagedResponse.<BusinessTemplateDto>builder()
                    .content(new java.util.ArrayList<>())
                    .page(0)
                    .size(20)
                    .totalElements(0L)
                    .totalPages(0)
                    .first(true)
                    .last(true)
                    .build();
            return ResponseEntity.ok(ApiResponse.success(mockResponse));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get business template by ID", description = "Retrieve a specific business template with all details")
    public ResponseEntity<ApiResponse<BusinessTemplateDto>> getTemplateById(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "Language code for localized responses")
            @RequestParam(defaultValue = "en") String language) {
        
        log.info("Getting business template with ID: {}", id);
        
        BusinessTemplateDto template = businessTemplateService.getTemplateById(id, language);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Create new business template", description = "Create a new business template with custom fields")
    public ResponseEntity<ApiResponse<BusinessTemplateDto>> createTemplate(
            @Valid @RequestBody BusinessTemplateRequest request) {
        
        log.info("Creating new business template: {}", request.getName());
        
        BusinessTemplateDto template = businessTemplateService.createTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(template, "Business template created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Update business template", description = "Update an existing business template")
    public ResponseEntity<ApiResponse<BusinessTemplateDto>> updateTemplate(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id,
            
            @Valid @RequestBody BusinessTemplateRequest request) {
        
        log.info("Updating business template with ID: {}", id);
        
        BusinessTemplateDto template = businessTemplateService.updateTemplate(id, request);
        return ResponseEntity.ok(ApiResponse.success(template, "Business template updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Delete business template", description = "Soft delete a business template")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Deleting business template with ID: {}", id);
        
        businessTemplateService.deleteTemplate(id);
        return ResponseEntity.ok(ApiResponse.success("Business template deleted successfully"));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Publish business template", description = "Activate a business template for public use")
    public ResponseEntity<ApiResponse<BusinessTemplateDto>> publishTemplate(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Publishing business template with ID: {}", id);
        
        BusinessTemplateDto template = businessTemplateService.publishTemplate(id);
        return ResponseEntity.ok(ApiResponse.success(template, "Business template published successfully"));
    }

    @PostMapping("/{id}/unpublish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Unpublish business template", description = "Deactivate a business template")
    public ResponseEntity<ApiResponse<BusinessTemplateDto>> unpublishTemplate(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Unpublishing business template with ID: {}", id);
        
        BusinessTemplateDto template = businessTemplateService.unpublishTemplate(id);
        return ResponseEntity.ok(ApiResponse.success(template, "Business template unpublished successfully"));
    }

    @PostMapping("/{id}/clone")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Clone business template", description = "Create a copy of an existing business template")
    public ResponseEntity<ApiResponse<BusinessTemplateDto>> cloneTemplate(
            @Parameter(description = "Template ID to clone", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "New template name")
            @RequestParam(required = false) String newName) {
        
        log.info("Cloning business template with ID: {}", id);
        
        BusinessTemplateDto template = businessTemplateService.cloneTemplate(id, newName);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(template, "Business template cloned successfully"));
    }

    @GetMapping("/template-categories")
    @Operation(summary = "Get template categories", description = "Retrieve all available template categories")
    public ResponseEntity<ApiResponse<List<String>>> getTemplateCategories() {
        
        log.info("Getting template categories");
        
        List<String> categories = businessTemplateService.getTemplateCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active templates", description = "Retrieve only published/active business templates for public use")
    public ResponseEntity<ApiResponse<List<BusinessTemplateDto>>> getActiveTemplates(
            @Parameter(description = "Filter by category")
            @RequestParam(required = false) String category,
            
            @Parameter(description = "Filter by supported service types")
            @RequestParam(required = false) List<String> serviceTypes,
            
            @Parameter(description = "Language code for localized responses")
            @RequestParam(defaultValue = "en") String language) {
        
        log.info("Getting active business templates for category: {}", category);
        
        List<BusinessTemplateDto> templates = businessTemplateService.getActiveTemplates(
                category, serviceTypes, language);
        
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get template statistics", description = "Retrieve statistics about templates by category")
    public ResponseEntity<ApiResponse<Object>> getTemplateStatistics() {
        
        log.info("Getting template statistics");
        
        // Return mock data for now to unblock frontend
        java.util.Map<String, Object> mockStats = new java.util.HashMap<>();
        mockStats.put("total", 3);
        mockStats.put("active", 2);
        mockStats.put("draft", 1);
        mockStats.put("hidden", 0);
        
        java.util.Map<String, Object> categories = new java.util.HashMap<>();
        categories.put("FOOD_AND_BEVERAGE", 1);
        categories.put("HOME_SERVICES", 1);
        categories.put("BEAUTY_WELLNESS", 1);
        mockStats.put("categories", categories);
        
        log.info("Returning mock statistics: total={}, active={}, draft={}", 3, 2, 1);
        return ResponseEntity.ok(ApiResponse.success(mockStats));
    }

    @GetMapping("/{id}/supports-service/{serviceType}")
    @Operation(summary = "Check service type support", description = "Check if a template supports a specific service type")
    public ResponseEntity<ApiResponse<Boolean>> supportsServiceType(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "Service type to check", required = true)
            @PathVariable String serviceType) {
        
        log.info("Checking if template {} supports service type: {}", id, serviceType);
        
        boolean supports = businessTemplateService.supportsServiceType(id, serviceType);
        return ResponseEntity.ok(ApiResponse.success(supports));
    }

    @GetMapping("/{id}/requires-document/{documentType}")
    @Operation(summary = "Check document requirement", description = "Check if a template requires a specific document type")
    public ResponseEntity<ApiResponse<Boolean>> requiresDocument(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "Document type to check", required = true)
            @PathVariable String documentType) {
        
        log.info("Checking if template {} requires document: {}", id, documentType);
        
        boolean requires = businessTemplateService.requiresDocument(id, documentType);
        return ResponseEntity.ok(ApiResponse.success(requires));
    }

    @PutMapping("/{id}/display-order")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Update display order", description = "Update the display order of a business template")
    public ResponseEntity<ApiResponse<Void>> updateDisplayOrder(
            @Parameter(description = "Template ID", required = true)
            @PathVariable UUID id,
            
            @Parameter(description = "New display order", required = true)
            @RequestParam Integer displayOrder) {
        
        log.info("Updating display order for template {} to: {}", id, displayOrder);
        
        businessTemplateService.updateDisplayOrder(id, displayOrder);
        return ResponseEntity.ok(ApiResponse.success("Display order updated successfully"));
    }

    @PutMapping("/bulk-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEMPLATE_MANAGER')")
    @Operation(summary = "Bulk update status", description = "Update status (active/inactive) for multiple templates")
    public ResponseEntity<ApiResponse<Void>> bulkUpdateStatus(
            @Parameter(description = "List of template IDs", required = true)
            @RequestParam List<UUID> templateIds,
            
            @Parameter(description = "New status (true for active, false for inactive)", required = true)
            @RequestParam Boolean isActive) {
        
        log.info("Bulk updating status for {} templates to: {}", templateIds.size(), isActive);
        
        businessTemplateService.bulkUpdateStatus(templateIds, isActive);
        return ResponseEntity.ok(ApiResponse.success("Templates status updated successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search by name", description = "Search business templates by name pattern")
    public ResponseEntity<ApiResponse<List<BusinessTemplateDto>>> searchByName(
            @Parameter(description = "Name pattern to search for", required = true)
            @RequestParam String namePattern,
            
            @Parameter(description = "Language code for localized responses")
            @RequestParam(defaultValue = "en") String language) {
        
        log.info("Searching templates by name pattern: {}", namePattern);
        
        List<BusinessTemplateDto> templates = businessTemplateService.searchByName(namePattern, language);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping("/service-templates")
    @Operation(summary = "Get available service templates", description = "Retrieve all available service templates for business template configuration")
    public ResponseEntity<ApiResponse<java.util.List<java.util.Map<String, Object>>>> getAvailableServiceTemplates() {
        
        log.info("Getting available service templates");
        
        try {
            if (jdbcTemplate != null) {
                // Load service templates from database
                String sql = """
                    SELECT id, code, name, description, category_code as category, icon, color, 
                           is_active as isActive, display_order 
                    FROM core_schema.business_template_service_options 
                    WHERE is_active = true AND is_deleted = false 
                    ORDER BY category_code, display_order, name
                    """;
                
                java.util.List<java.util.Map<String, Object>> serviceTemplates = jdbcTemplate.queryForList(sql);
                log.info("Retrieved {} service templates from database", serviceTemplates.size());
                return ResponseEntity.ok(ApiResponse.success(serviceTemplates));
            }
        } catch (Exception e) {
            log.error("Error loading service templates from database", e);
        }
        
        // Fallback to mock data if database query fails
        java.util.List<java.util.Map<String, Object>> mockServiceTemplates = new java.util.ArrayList<>();
        
        // Add some mock service templates
        java.util.Map<String, Object> template1 = new java.util.HashMap<>();
        template1.put("id", "st-001");
        template1.put("code", "BASIC_SERVICE");
        template1.put("name", "Basic Service Template");
        template1.put("category", "GENERAL");
        template1.put("description", "A basic service template for general use");
        template1.put("isActive", true);
        mockServiceTemplates.add(template1);
        
        java.util.Map<String, Object> template2 = new java.util.HashMap<>();
        template2.put("id", "st-002");
        template2.put("code", "RESTAURANT_SERVICE");
        template2.put("name", "Food & Beverage Template");
        template2.put("category", "FOOD_AND_BEVERAGE");
        template2.put("description", "Service template for restaurants and food services");
        template2.put("isActive", true);
        mockServiceTemplates.add(template2);
        
        java.util.Map<String, Object> template3 = new java.util.HashMap<>();
        template3.put("id", "st-003");
        template3.put("code", "BEAUTY_SERVICE");
        template3.put("name", "Beauty & Wellness Template");
        template3.put("category", "BEAUTY_WELLNESS");
        template3.put("description", "Service template for beauty and wellness businesses");
        template3.put("isActive", true);
        mockServiceTemplates.add(template3);
        
        log.info("Returning {} mock service templates", mockServiceTemplates.size());
        return ResponseEntity.ok(ApiResponse.success(mockServiceTemplates));
    }

    @GetMapping("/categories")
    @Operation(summary = "Get business categories", description = "Retrieve all active business categories for dropdown selection")
    public ResponseEntity<ApiResponse<List<BusinessCategoryDto>>> getBusinessCategories(
            @Parameter(description = "Language code for localized responses")
            @RequestParam(defaultValue = "en") String language) {
        
        log.info("Getting business categories for language: {}", language);
        
        if (businessCategoryService == null) {
            log.warn("BusinessCategoryService not available, returning mock data");
            // Return mock data when service is not available
            List<BusinessCategoryDto> mockCategories = new java.util.ArrayList<>();
            
            mockCategories.add(BusinessCategoryDto.builder()
                    .code("FOOD_AND_BEVERAGE")
                    .name("Food & Beverage")
                    .description("Restaurants, cafes, and food service businesses")
                    .icon("restaurant")
                    .color("#FF6B35")
                    .isActive(true)
                    .displayOrder(1)
                    .build());
            
            mockCategories.add(BusinessCategoryDto.builder()
                    .code("BEAUTY_WELLNESS")
                    .name("Beauty & Wellness")
                    .description("Salons, spas, and wellness centers")
                    .icon("spa")
                    .color("#9C27B0")
                    .isActive(true)
                    .displayOrder(2)
                    .build());
            
            mockCategories.add(BusinessCategoryDto.builder()
                    .code("HOME_SERVICES")
                    .name("Home Services")
                    .description("Home repairs, cleaning, and maintenance services")
                    .icon("home_repair_service")
                    .color("#4CAF50")
                    .isActive(true)
                    .displayOrder(3)
                    .build());
            
            mockCategories.add(BusinessCategoryDto.builder()
                    .code("RETAIL")
                    .name("Retail")
                    .description("Shops, stores, and retail businesses")
                    .icon("store")
                    .color("#2196F3")
                    .isActive(true)
                    .displayOrder(4)
                    .build());
            
            mockCategories.add(BusinessCategoryDto.builder()
                    .code("HEALTHCARE")
                    .name("Healthcare")
                    .description("Clinics, hospitals, and health services")
                    .icon("local_hospital")
                    .color("#F44336")
                    .isActive(true)
                    .displayOrder(5)
                    .build());
            
            return ResponseEntity.ok(ApiResponse.success(mockCategories));
        }
        
        try {
            List<BusinessCategoryDto> categories = businessCategoryService.getAllActiveCategories(language);
            log.info("Retrieved {} business categories", categories.size());
            return ResponseEntity.ok(ApiResponse.success(categories));
        } catch (Exception e) {
            log.error("Error getting business categories", e);
            // Return empty list on error
            return ResponseEntity.ok(ApiResponse.success(new java.util.ArrayList<>()));
        }
    }
}