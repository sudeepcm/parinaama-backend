package com.parinaama.entities.registration;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Registration status history entity to track status changes
 */
@Entity
@Table(name = "registration_status_history", schema = "core_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RegistrationStatusHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id", nullable = false)
    private EnterpriseRegistration registration;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status")
    private EnterpriseRegistration.RegistrationStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false)
    private EnterpriseRegistration.RegistrationStatus toStatus;

    @Size(max = 100)
    @Column(name = "changed_by")
    private String changedBy;

    @Size(max = 1000)
    @Column(name = "description")
    private String description;

    @Size(max = 2000)
    @Column(name = "notes")
    private String notes;

    @Column(name = "is_system_generated")
    @Builder.Default
    private Boolean isSystemGenerated = false;
}