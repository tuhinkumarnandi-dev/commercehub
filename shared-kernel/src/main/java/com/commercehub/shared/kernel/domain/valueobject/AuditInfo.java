package com.commercehub.shared.kernel.domain.valueobject;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * AuditInfo Value Object.
 *
 * <p>Captures who created/modified an entity and when.
 * Embedded in aggregates that require audit trails — which in a
 * financial/e-commerce domain is almost everything.
 *
 * <p><b>Why a Value Object and not JPA @CreatedDate / @LastModifiedDate?</b>
 * Those annotations are infrastructure concerns — they only work when
 * Spring Data is managing the entity. Our domain model has no Spring dependency.
 * AuditInfo is a first-class domain concept that can be reasoned about,
 * tested, and passed around without any framework.
 *
 * <p><b>createdBy / updatedBy:</b>
 * These are user IDs (UUID), not usernames. Usernames can change;
 * UUIDs are stable. The UI layer resolves UUIDs to display names as needed.
 *
 * <p><b>Immutability strategy:</b>
 * {@code withUpdate()} returns a new AuditInfo with updated fields,
 * preserving the original createdAt/createdBy. This is safe across
 * concurrent reads.
 */
public record AuditInfo(
        Instant createdAt,
        UUID createdBy,
        Instant updatedAt,
        UUID updatedBy
) implements ValueObject {

    public AuditInfo {
        Objects.requireNonNull(createdAt, "createdAt cannot be null");
        // createdBy can be null for system-generated records
        Objects.requireNonNull(updatedAt, "updatedAt cannot be null");
        // updatedBy can be null for initial creation
    }

    /**
     * Creates AuditInfo for a new entity being created by a user.
     */
    public static AuditInfo createdBy(UUID userId) {
        var now = Instant.now();
        return new AuditInfo(now, userId, now, userId);
    }

    /**
     * Creates AuditInfo for a system-generated entity (no user context).
     */
    public static AuditInfo createdBySystem() {
        var now = Instant.now();
        return new AuditInfo(now, null, now, null);
    }

    /**
     * Returns a new AuditInfo reflecting an update by the given user.
     * Original createdAt and createdBy are preserved — creation metadata is immutable.
     */
    public AuditInfo withUpdate(UUID updatedByUser) {
        return new AuditInfo(this.createdAt, this.createdBy,
                Instant.now(), updatedByUser);
    }

    /**
     * Returns a new AuditInfo reflecting a system-triggered update.
     */
    public AuditInfo withSystemUpdate() {
        return new AuditInfo(this.createdAt, this.createdBy, Instant.now(), null);
    }
}
