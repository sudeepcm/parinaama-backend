package com.parinaama.entities.template;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Business category entity - defines configurable business categories for templates
 */
@Entity
@Table(name = "business_categories", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BusinessCategory extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @NotBlank
    @Size(max = 50)
    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @Size(max = 20)
    @Column(name = "icon")
    private String icon;

    @Size(max = 20)
    @Column(name = "color")
    private String color;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    // Multi-language support
    @ElementCollection
    @CollectionTable(
            name = "business_category_translations",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_category_id")
    )
    @MapKeyColumn(name = "language_code")
    @Column(name = "translated_name")
    @Builder.Default
    private java.util.Map<String, String> nameTranslations = new java.util.HashMap<>();

    @ElementCollection
    @CollectionTable(
            name = "business_category_description_translations",
            schema = "core_schema",
            joinColumns = @JoinColumn(name = "business_category_id")
    )
    @MapKeyColumn(name = "language_code")
    @Column(name = "translated_description", length = 1000)
    @Builder.Default
    private java.util.Map<String, String> descriptionTranslations = new java.util.HashMap<>();

    // Helper methods for localized content
    public String getLocalizedName(String languageCode) {
        return nameTranslations.getOrDefault(languageCode, name);
    }

    public String getLocalizedDescription(String languageCode) {
        return descriptionTranslations.getOrDefault(languageCode, description);
    }
}