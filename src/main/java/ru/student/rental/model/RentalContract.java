package ru.student.rental.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Договор аренды. Период задан полуинтервалом [startDate, endDate):
 * дата окончания в аренду не входит.
 */
public record RentalContract(
        long id,
        Property property,
        Tenant tenant,
        LocalDate startDate,
        LocalDate endDate
) {

    public RentalContract {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор договора должен быть положительным");
        }
        Objects.requireNonNull(property, "Объект недвижимости не может быть null");
        Objects.requireNonNull(tenant, "Арендатор не может быть null");
        Objects.requireNonNull(startDate, "Дата начала не может быть null");
        Objects.requireNonNull(endDate, "Дата окончания не может быть null");
        if (!startDate.isBefore(endDate)) {
            throw new IllegalArgumentException("Дата начала должна быть раньше даты окончания");
        }
    }

    /**
     * Число суток аренды. Дата окончания в период не входит.
     */
    public long durationDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * Возвращает true, если период этого договора пересекается с указанным.
     */
    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        Objects.requireNonNull(otherStart, "Дата начала не может быть null");
        Objects.requireNonNull(otherEnd, "Дата окончания не может быть null");
        return startDate.isBefore(otherEnd) && otherStart.isBefore(endDate);
    }
}
