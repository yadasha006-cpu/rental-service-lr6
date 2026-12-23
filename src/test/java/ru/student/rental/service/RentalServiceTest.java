package ru.student.rental.service;

import java.time.LocalDate;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.student.rental.model.Owner;
import ru.student.rental.model.Property;
import ru.student.rental.model.RentalContract;
import ru.student.rental.model.Tenant;
import ru.student.rental.repository.InMemoryRentalContractRepository;

/**
 * 
 */
class RentalServiceTest {

    private RentalService rentalService;
    private SimpleMeterRegistry registry;
    private Property property;
    private Tenant firstTenant;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        rentalService = new RentalService(new InMemoryRentalContractRepository(), registry);
        Owner owner = new Owner(1, "Анна Петрова");
        property = new Property(1, "Москва, ул. Тверская, д. 10", owner);
        firstTenant = new Tenant(1, "Иван Соколов");
    }

    @Test
    @DisplayName("Успешный сценарий: договор оформлен для свободного объекта")
    void createsContractForAvailableProperty() {
        RentalContract contract = contract(
                1,
                firstTenant,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 11, 1)
        );

        RentalContract created = rentalService.createContract(contract);

        assertEquals(contract, created);
        assertEquals(1, count("application.operations"));
        assertEquals(1, count("application.operations.success"));
        assertEquals(1, count("rental.bookings.success"));
        assertEquals(0, count("application.operations.error"));
    }

    @Test
    @DisplayName("Ошибочный сценарий: повторное оформление того же договора")
    void rejectsDuplicateContractNumber() {
        RentalContract contract = contract(
                1,
                firstTenant,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 11, 1)
        );
        rentalService.createContract(contract);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.createContract(contract)
        );
        assertEquals("Договор с идентификатором 1 уже существует", exception.getMessage());
        assertEquals(2, count("application.operations"));
        assertEquals(1, count("application.operations.success"));
        assertEquals(1, count("application.operations.error"));
    }

    @Test
    @DisplayName("Индивидуальное задание: запрет пересечения периодов аренды")
    void rejectsOverlappingRentalPeriodForSameProperty() {
        rentalService.createContract(contract(
                1,
                firstTenant,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 11, 1)
        ));
        Tenant secondTenant = new Tenant(2, "Мария Волкова");
        RentalContract overlappingContract = contract(
                2,
                secondTenant,
                LocalDate.of(2026, 10, 20),
                LocalDate.of(2026, 11, 20)
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> rentalService.createContract(overlappingContract)
        );
        assertEquals("Объект уже арендован в выбранный период", exception.getMessage());
        assertEquals(1, count("rental.bookings.success"));
        assertEquals(1, count("rental.bookings.occupied"));
        assertEquals(1, count("application.operations.error"));
    }

    @Test
    @DisplayName("Длительность договора считается в днях")
    void reportsRentalDurationInDays() {
        RentalContract contract = contract(
                1,
                firstTenant,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 11, 1)
        );

        assertEquals(31, contract.durationDays());
    }

    @Test
    @DisplayName("Аренда со дня окончания предыдущего договора разрешена")
    void allowsAdjacentRentalPeriod() {
        rentalService.createContract(contract(
                1,
                firstTenant,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 11, 1)
        ));
        Tenant secondTenant = new Tenant(2, "Мария Волкова");
        RentalContract nextContract = contract(
                2,
                secondTenant,
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 12, 1)
        );

        rentalService.createContract(nextContract);
    }

    private RentalContract contract(
            long id,
            Tenant tenant,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return new RentalContract(id, property, tenant, startDate, endDate);
    }

    private double count(String name) {
        return registry.get(name).counter().count();
    }
}
