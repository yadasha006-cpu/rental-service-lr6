# Сервис аренды недвижимости

Лабораторная работа №6, вариант 14. Мониторинг приложения через Micrometer, Prometheus и Grafana.

## Запуск

Jenkins занимает порт 8080, поэтому метрики приложения открываются на порту 8081.

```powershell
mvn package
java -jar target\rental-service-1.0-SNAPSHOT.jar
```

Метрики: http://localhost:8081/metrics

Prometheus уже настроен на `localhost:8081`. Интерфейс: http://localhost:9090
Grafana: http://localhost:3000

## Метрики

| Метрика | Что считает |
| --- | --- |
| `application_operations_total` | все операции бронирования |
| `application_operations_success_total` | успешные операции |
| `application_operations_error_total` | ошибочные операции |
| `rental_bookings_success_total` | успешное бронирование объекта |
| `rental_bookings_occupied_total` | попытка забронировать уже занятый объект |
| `application_operation_duration_seconds` | длительность операции |

При старте приложение выполняет три операции: одно успешное бронирование, одну попытку занять уже арендованный объект и один повтор номера договора. Поэтому сразу видно `operations = 3`, `success = 1`, `errors = 2`.

## Grafana

1. Data source Prometheus, URL `http://localhost:9090`, Save & test.
2. Dashboards → New → Import → файл `monitoring/grafana-dashboard.json`.
3. Выбрать созданный Prometheus.

## Git

Проект лежит в папке `LR6` и ещё не отправлен в Git. После push Jenkins должен снова пройти Checkout, Build, Static Analysis, Test и Package.
