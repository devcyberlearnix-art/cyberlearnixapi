package com.example.instructorservice.config;

import org.eclipse.persistence.config.SessionCustomizer;
import org.eclipse.persistence.descriptors.ClassDescriptor;
import org.eclipse.persistence.internal.helper.DatabaseField;
import org.eclipse.persistence.internal.helper.DatabaseTable;
import org.eclipse.persistence.mappings.DatabaseMapping;
import org.eclipse.persistence.mappings.DirectToFieldMapping;
import org.eclipse.persistence.sessions.Session;

import java.util.Vector;

public class EclipseLinkSnakeCaseCustomizer implements SessionCustomizer {

    @Override
    public void customize(Session session) throws Exception {
        for (ClassDescriptor descriptor : session.getDescriptors().values()) {
            if (descriptor.getJavaClass() == null) continue;

            // 1. Table name: if default class name, convert to snake_case
            Vector<DatabaseTable> tables = descriptor.getTables();
            if (tables != null) {
                for (DatabaseTable table : tables) {
                    String name = table.getName();
                    if (name != null && name.equalsIgnoreCase(descriptor.getJavaClass().getSimpleName())) {
                        table.setName(toSnakeCase(descriptor.getJavaClass().getSimpleName()));
                    }
                }
            }

            // 2. Direct field mappings: if column name equals attribute name, convert to snake_case
            for (DatabaseMapping mapping : descriptor.getMappings()) {
                if (mapping.isDirectToFieldMapping()) {
                    DirectToFieldMapping direct = (DirectToFieldMapping) mapping;
                    DatabaseField field = direct.getField();
                    if (field != null) {
                        String attrName = mapping.getAttributeName();
                        String fieldName = field.getName();
                        if (fieldName != null && fieldName.equalsIgnoreCase(attrName)) {
                            field.setName(toSnakeCase(attrName));
                        }
                    }
                }
            }
        }
    }

    public static String toSnakeCase(String str) {
        if (str == null || str.isEmpty()) return str;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0 && str.charAt(i - 1) != '_') {
                    sb.append('_');
                }
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}

