package com.parinaama.entities.servicetemplate;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * BookingUnit entity - Represents booking unit types for service templates
 * Simplified to focus on unit type definition only, matching the UI implementation
 */
@Entity
@Table(name = "booking_units", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BookingUnit extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @NotBlank
    @Size(max = 100)
    @Column(name = "unit_type", nullable = false)
    private String unitType; // Direct string values: "Per Room", "Per Person", "Per Hour", etc.

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private UnitStatus status = UnitStatus.ACTIVE;

    // Predefined unit types matching the UI mock data
    public static final String UNIT_TYPE_PER_ROOM = "Per Room";
    public static final String UNIT_TYPE_PER_PERSON = "Per Person";
    public static final String UNIT_TYPE_PER_HOUR = "Per Hour";
    public static final String UNIT_TYPE_PER_DAY = "Per Day";
    public static final String UNIT_TYPE_PER_SQUARE_METER = "Per Square Meter";
    public static final String UNIT_TYPE_PER_VEHICLE = "Per Vehicle";
    public static final String UNIT_TYPE_PER_PACKAGE = "Per Package";
    public static final String UNIT_TYPE_PER_ITEM = "Per Item";
    public static final String UNIT_TYPE_PER_SESSION = "Per Session";
    public static final String UNIT_TYPE_PER_SERVICE = "Per Service";

    public enum UnitStatus {
        ACTIVE,
        INACTIVE
    }

    /**
     * Get unit type display label
     */
    public String getUnitTypeLabel() {
        return this.unitType != null ? this.unitType : "Unknown Unit Type";
    }

    /**
     * Check if this is a predefined unit type
     */
    public boolean isPredefinedUnitType() {
        return UNIT_TYPE_PER_ROOM.equals(unitType) ||
               UNIT_TYPE_PER_PERSON.equals(unitType) ||
               UNIT_TYPE_PER_HOUR.equals(unitType) ||
               UNIT_TYPE_PER_DAY.equals(unitType) ||
               UNIT_TYPE_PER_SQUARE_METER.equals(unitType) ||
               UNIT_TYPE_PER_VEHICLE.equals(unitType) ||
               UNIT_TYPE_PER_PACKAGE.equals(unitType) ||
               UNIT_TYPE_PER_ITEM.equals(unitType) ||
               UNIT_TYPE_PER_SESSION.equals(unitType) ||
               UNIT_TYPE_PER_SERVICE.equals(unitType);
    }

    /**
     * Validate booking unit data
     */
    public boolean isValid() {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        if (unitType == null || unitType.trim().isEmpty()) {
            return false;
        }
        if (description != null && description.length() > 500) {
            return false;
        }
        return true;
    }

    /**
     * Create a summary for display purposes
     */
    public BookingUnitSummary getSummary() {
        return BookingUnitSummary.builder()
                .id(getId().toString())
                .name(name)
                .description(description)
                .unitType(unitType)
                .unitTypeLabel(getUnitTypeLabel())
                .status(status.name().toLowerCase())
                .createdAt(getCreatedAt() != null ? getCreatedAt().toString() : null)
                .updatedAt(getUpdatedAt() != null ? getUpdatedAt().toString() : null)
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingUnitSummary {
        private String id;
        private String name;
        private String description;
        private String unitType;
        private String unitTypeLabel;
        private String status;
        private String createdAt;
        private String updatedAt;
    }

    /**
     * Helper method to create standard booking units
     */
    public static BookingUnit createStandardUnit(String unitType, String description) {
        return BookingUnit.builder()
                .name(unitType)
                .description(description != null ? description : "Charged " + unitType.toLowerCase())
                .unitType(unitType)
                .status(UnitStatus.ACTIVE)
                .build();
    }

    /**
     * Get all predefined unit types
     */
    public static java.util.List<String> getPredefinedUnitTypes() {
        return java.util.List.of(
            UNIT_TYPE_PER_ROOM,
            UNIT_TYPE_PER_PERSON,
            UNIT_TYPE_PER_HOUR,
            UNIT_TYPE_PER_DAY,
            UNIT_TYPE_PER_SQUARE_METER,
            UNIT_TYPE_PER_VEHICLE,
            UNIT_TYPE_PER_PACKAGE,
            UNIT_TYPE_PER_ITEM,
            UNIT_TYPE_PER_SESSION,
            UNIT_TYPE_PER_SERVICE
        );
    }

    /**
     * Update the booking unit with new data
     */
    public void updateFromData(String newName, String newDescription, String newUnitType, UnitStatus newStatus) {
        if (newName != null && !newName.trim().isEmpty()) {
            this.name = newName.trim();
        }
        if (newDescription != null) {
            this.description = newDescription.trim().isEmpty() ? null : newDescription.trim();
        }
        if (newUnitType != null && !newUnitType.trim().isEmpty()) {
            this.unitType = newUnitType.trim();
        }
        if (newStatus != null) {
            this.status = newStatus;
        }
    }

    /**
     * Clone this booking unit with a new name
     */
    public BookingUnit cloneWithNewName(String newName) {
        return BookingUnit.builder()
                .name(newName != null ? newName : this.name + " (Copy)")
                .description(this.description)
                .unitType(this.unitType)
                .status(UnitStatus.ACTIVE) // New cloned units start as active
                .build();
    }
}