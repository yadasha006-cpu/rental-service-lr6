package ru.student.rental.repository;

import ru.student.rental.model.RentalContract;

import java.util.List;
import java.util.Optional;

/**
 * Абстракция хранилища договоров. Сервис зависит от интерфейса,
 * поэтому реализацию хранилища можно заменить без изменения сервиса.
 */
public interface RentalContractRepository {

    void save(RentalContract contract);

    Optional<RentalContract> findById(long id);

    List<RentalContract> findByPropertyId(long propertyId);
}
