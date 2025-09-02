package com.parinaama.platform.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for BusinessCategory entity
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Business Category DTO")
public class BusinessCategoryDto {

    @Schema(description = "Category ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Category name", example = "Food & Beverage", required = true)
    private String name;

    @Schema(description = "Category code", example = "FOOD_AND_BEVERAGE", required = true)
    private String code;

    @Schema(description = "Category description", example = "Restaurants, cafes, and food service businesses")
    private String description;

    @Schema(description = "Category icon", example = "restaurant")
    private String icon;

    @Schema(description = "Category color", example = "#FF6B35")
    private String color;

    @Schema(description = "Is category active", example = "true")
    private Boolean isActive;

    @Schema(description = "Display order", example = "1")
    private Integer displayOrder;

    @Schema(description = "Name translations for different languages")
    private Map<String, String> nameTranslations;

    @Schema(description = "Description translations for different languages")
    private Map<String, String> descriptionTranslations;

    @Schema(description = "Localized name based on requested language")
    private String localizedName;

    @Schema(description = "Localized description based on requested language")
    private String localizedDescription;

    @Schema(description = "Creation timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    @Schema(description = "Created by user")
    private String createdBy;

    @Schema(description = "Updated by user")
    private String updatedBy;
}