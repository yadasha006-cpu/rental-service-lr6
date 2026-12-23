package ru.student.rental.model;

import java.util.Objects;

/**
 * Владелец объекта недвижимости.
 */
public record Owner(long id, String fullName) {

    public Owner {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор владельца должен быть положительным");
        }
        Objects.requireNonNull(fullName, "Имя владельца не может быть null");
        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Имя владельца не может быть пустым");
        }
    }
}
