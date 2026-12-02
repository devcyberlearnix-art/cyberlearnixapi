package com.example.admin.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.UUID;

/**
 * Standard Jakarta Persistence AttributeConverter that safely handles nullable UUID columns.
 * Prevents EclipseLink's default UUIDConverter from throwing NullPointerException on null database values.
 */
@Converter(autoApply = true)
public class NullSafeUuidConverter implements AttributeConverter<UUID, Object> {

    @Override
    public Object convertToDatabaseColumn(UUID attribute) {
        return attribute;
    }

    @Override
    public UUID convertToEntityAttribute(Object dbData) {
        if (dbData == null) {
            return null;
        }
        if (dbData instanceof UUID) {
            return (UUID) dbData;
        }
        try {
            return UUID.fromString(dbData.toString());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

