package ru.student.rental.service;

import java.time.LocalDate;
import java.util.Objects;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ru.student.rental.model.RentalContract;
import ru.student.rental.repository.RentalContractRepository;

/**
 * Содержит бизнес-логику оформления аренды и обновляет метрики мониторинга.
 */
public final class RentalService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RentalService.class);

    private final RentalContractRepository repository;
    private final MeterRegistry registry;
    private final Counter operations;
    private final Counter successfulOperations;
    private final Counter failedOperations;
    private final Counter successfulBookings;
    private final Counter occupiedBookings;
    private final Timer operationDuration;

    /**
     * Constructor Injection: хранилище и реестр метрик передаются извне.
     */
    public RentalService(RentalContractRepository repository, MeterRegistry registry) {
        this.repository = Objects.requireNonNull(repository, "Хранилище не может быть null");
        this.registry = Objects.requireNonNull(registry, "Реестр метрик не может быть null");
        this.operations = Counter.builder("application.operations")
                .description("Количество операций бронирования")
                .register(registry);
        this.successfulOperations = Counter.builder("application.operations.success")
                .description("Количество успешных операций")
                .register(registry);
        this.failedOperations = Counter.builder("application.operations.error")
                .description("Количество ошибочных операций")
                .register(registry);
        this.successfulBookings = Counter.builder("rental.bookings.success")
                .description("Успешные бронирования объекта недвижимости")
                .register(registry);
        this.occupiedBookings = Counter.builder("rental.bookings.occupied")
                .description("Попытки забронировать уже занятый объект")
                .register(registry);
        this.operationDuration = Timer.builder("application.operation.duration")
                .description("Длительность операции бронирования")
                .register(registry);
    }

    public RentalContract createContract(RentalContract contract) {
        Objects.requireNonNull(contract, "Договор не может быть null");
        Timer.Sample sample = Timer.start(registry);
        operations.increment();
        LOGGER.info(
                "Получен запрос на бронирование объекта {}: договор {}, период {} — {}",
                contract.property().id(),
                contract.id(),
                contract.startDate(),
                contract.endDate()
        );

        try {
            if (repository.findById(contract.id()).isPresent()) {
                failedOperations.increment();
                LOGGER.error(
                        "Не удалось оформить бронирование: договор {} уже существует",
                        contract.id()
                );
                throw new IllegalArgumentException(
                        "Договор с идентификатором " + contract.id() + " уже существует"
                );
            }

            if (!isPropertyAvailable(
                    contract.property().id(),
                    contract.startDate(),
                    contract.endDate()
            )) {
                occupiedBookings.increment();
                failedOperations.increment();
                LOGGER.warn(
                        "Объект {} уже забронирован в выбранный период {} — {}",
                        contract.property().id(),
                        contract.startDate(),
                        contract.endDate()
                );
                throw new IllegalStateException(
                        "Объект уже арендован в выбранный период"
                );
            }

            repository.save(contract);
            successfulOperations.increment();
            successfulBookings.increment();
            LOGGER.info(
                    "Бронирование оформлено: договор {}, объект {}, арендатор {}",
                    contract.id(),
                    contract.property().address(),
                    contract.tenant().fullName()
            );
            return contract;
        } finally {
            sample.stop(operationDuration);
        }
    }

    public boolean isPropertyAvailable(long propertyId, LocalDate startDate, LocalDate endDate) {
        if (propertyId <= 0) {
            throw new IllegalArgumentException("Идентификатор объекта должен быть положительным");
        }
        Objects.requireNonNull(startDate, "Дата начала не может быть null");
        Objects.requireNonNull(endDate, "Дата окончания не может быть null");
        if (!startDate.isBefore(endDate)) {
            throw new IllegalArgumentException("Дата начала должна быть раньше даты окончания");
        }

        return repository.findByPropertyId(propertyId).stream()
                .noneMatch(existing -> existing.overlaps(startDate, endDate));
    }
}
