package ru.student.rental.metrics;

import com.sun.net.httpserver.HttpServer;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

import ru.student.rental.model.Owner;
import ru.student.rental.model.Property;
import ru.student.rental.model.RentalContract;
import ru.student.rental.model.Tenant;
import ru.student.rental.service.RentalService;

/**
 * Учебные адреса, которыми на защите повторяют операции уже после старта.
 * /demo/success оформляет новое бронирование, /demo/error пытается занять занятый объект.
 */
public final class DemoEndpoints {

    private DemoEndpoints() {
    }

    public static void register(HttpServer server, RentalService rentalService, Property busyApartment) {
        AtomicLong nextId = new AtomicLong(100);
        Owner owner = busyApartment.owner();

        server.createContext("/demo/success", exchange -> {
            long id = nextId.getAndIncrement();
            Property property = new Property(id, "Москва, демо-объект " + id, owner);
            RentalContract contract = new RentalContract(
                    id,
                    property,
                    new Tenant(id, "Демо арендатор " + id),
                    LocalDate.of(2027, 1, 1),
                    LocalDate.of(2027, 2, 1)
            );
            rentalService.createContract(contract);
            MetricsServer.writeText(exchange, 200, "Успешное бронирование выполнено, договор " + id);
        });

        server.createContext("/demo/error", exchange -> {
            long id = nextId.getAndIncrement();
            RentalContract overlapping = new RentalContract(
                    id,
                    busyApartment,
                    new Tenant(id, "Демо арендатор " + id),
                    LocalDate.of(2026, 10, 15),
                    LocalDate.of(2026, 10, 25)
            );
            try {
                rentalService.createContract(overlapping);
                MetricsServer.writeText(exchange, 200, "Операция неожиданно прошла успешно");
            } catch (IllegalStateException exception) {
                MetricsServer.writeText(exchange, 200, "Ошибка зафиксирована: " + exception.getMessage());
            }
        });
    }
}
