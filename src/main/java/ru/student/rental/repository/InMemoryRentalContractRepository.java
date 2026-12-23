package ru.student.rental.repository;

import ru.student.rental.model.RentalContract;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Реализация хранилища в оперативной памяти.
 */
public final class InMemoryRentalContractRepository implements RentalContractRepository {

    private final Map<Long, RentalContract> contracts = new HashMap<>();

    @Override
    public void save(RentalContract contract) {
        if (contracts.containsKey(contract.id())) {
            throw new IllegalArgumentException(
                    "Договор с идентификатором " + contract.id() + " уже существует"
            );
        }
        contracts.put(contract.id(), contract);
    }

    @Override
    public Optional<RentalContract> findById(long id) {
        return Optional.ofNullable(contracts.get(id));
    }

    @Override
    public List<RentalContract> findByPropertyId(long propertyId) {
        return contracts.values().stream()
                .filter(contract -> contract.property().id() == propertyId)
                .toList();
    }
}
