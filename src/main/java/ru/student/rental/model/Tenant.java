package ru.student.rental.model;

import java.util.Objects;

/**
 * Арендатор недвижимости.
 */
public record Tenant(long id, String fullName) {

    public Tenant {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор арендатора должен быть положительным");
        }
        Objects.requireNonNull(fullName, "Имя арендатора не может быть null");
        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Имя арендатора не может быть пустым");
        }
    }
}
