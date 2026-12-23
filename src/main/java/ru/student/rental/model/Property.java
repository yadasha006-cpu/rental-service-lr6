package ru.student.rental.model;

import java.util.Objects;

/**
 * Объект недвижимости, доступный для аренды.
 */
public record Property(long id, String address, Owner owner) {

    public Property {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор объекта должен быть положительным");
        }
        Objects.requireNonNull(address, "Адрес не может быть null");
        Objects.requireNonNull(owner, "Владелец не может быть null");
        if (address.isBlank()) {
            throw new IllegalArgumentException("Адрес не может быть пустым");
        }
    }
}
