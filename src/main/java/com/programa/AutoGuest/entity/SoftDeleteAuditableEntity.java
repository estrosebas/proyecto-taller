package com.programa.AutoGuest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import org.hibernate.annotations.SQLRestriction;

@MappedSuperclass
@SQLRestriction("deleted_at is null")
public abstract class SoftDeleteAuditableEntity extends AuditableEntity {

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void prepareForSoftDelete() {
    }

    protected String releaseUniqueValue(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return value;
        }

        Long id = getId();
        String marker = "~d" + Long.toUnsignedString(id != null ? id : System.nanoTime(), 36);
        int prefixLength = Math.max(0, maxLength - marker.length());
        String prefix = value.trim();
        if (prefix.length() > prefixLength) {
            prefix = prefix.substring(0, prefixLength);
        }
        return prefix + marker;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
