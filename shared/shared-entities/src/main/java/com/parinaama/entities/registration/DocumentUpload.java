package com.parinaama.entities.registration;

import com.parinaama.entities.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Document upload entity for enterprise registrations
 */
@Entity
@Table(name = "documents", schema = "files_schema")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DocumentUpload extends BaseEntity {

    @Column(name = "service_template_id", nullable = false)
    private String serviceTemplateId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "document_type", nullable = false)
    private String documentType;

    @NotBlank
    @Size(max = 255)
    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Size(max = 500)
    @Column(name = "file_url")
    private String fileUrl;

    @Column(name = "file_size")
    private Long fileSize;

    @Size(max = 50)
    @Column(name = "content_type")
    private String contentType;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Size(max = 1000)
    @Column(name = "verification_notes")
    private String verificationNotes;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "is_required")
    @Builder.Default
    private Boolean isRequired = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id")
    private EnterpriseRegistration registration;

    // File storage details
    @Size(max = 500)
    @Column(name = "storage_path")
    private String storagePath;

    @Size(max = 100)
    @Column(name = "storage_bucket")
    private String storageBucket;

    @Size(max = 500)
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    // Security
    @Size(max = 100)
    @Column(name = "file_hash")
    private String fileHash;

    @Column(name = "is_encrypted")
    @Builder.Default
    private Boolean isEncrypted = false;

    public enum DocumentStatus {
        PENDING,
        UPLOADED,
        VERIFIED,
        REJECTED
    }

    public enum VerificationStatus {
        PENDING,
        APPROVED,
        REJECTED,
        REQUIRES_REUPLOAD
    }

    // Helper methods
    public String getFormattedFileSize() {
        if (fileSize == null) return "Unknown";
        
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        } else {
            return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
        }
    }

    public boolean isImage() {
        return contentType != null && contentType.startsWith("image/");
    }

    public boolean isPdf() {
        return "application/pdf".equals(contentType);
    }
}