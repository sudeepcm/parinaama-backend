package com.parinaama.entities.template;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Option for dropdown, multi-select, radio, and checkbox fields
 */
@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldOption {

    @NotBlank
    @Size(max = 100)
    @Column(name = "option_value", nullable = false)
    private String value;

    @NotBlank
    @Size(max = 200)
    @Column(name = "option_label", nullable = false)
    private String label;

    // Note: Order is handled by @OrderColumn in the containing entity

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "is_disabled")
    @Builder.Default
    private Boolean isDisabled = false;

    @Size(max = 100)
    @Column(name = "option_group")
    private String group;

    @Size(max = 500)
    @Column(name = "option_description")
    private String description;

    // Note: Multi-language support for individual field options
    // will be handled at the field level for simplicity
    // To add localization later, we can create a separate entity
    
    // Helper methods
    public String getLocalizedLabel(String languageCode) {
        // For now, return the default label
        // Later can be enhanced with proper translation lookup
        return label;
    }
}