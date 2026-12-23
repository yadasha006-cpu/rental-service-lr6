# Отчёт. Лабораторная работа №5, вариант 14

Сервис аренды недвижимости. Основа — проект ЛР №4.

## Сборка

`mvn compile`, `mvn test`, `mvn package` и `mvn checkstyle:check` завершаются успешно. Тестов 5, ошибок 0. Checkstyle: 0 нарушений.

Тест длительности снова ожидает 31 день для периода 2026-10-01 — 2026-11-01. В последнем коммите ЛР №4 ожидалось 1, из-за этого этап Test в Jenkins падал.

## Статический анализ

Плагин `maven-checkstyle-plugin` 3.6.0, goal `checkstyle:check`, конфигурация `checkstyle.xml`, `failsOnError=true`. Проверяются и основной код, и тесты.

Эксперимент до исправления:

- файл: `src/main/java/ru/student/rental/service/RentalService.java`
- строка: 87
- правило: `LineLength`
- текст: `Line is longer than 120 characters (found 134)`
- причина: комментарий длиннее установленного предела, код при этом компилируется
- результат: BUILD FAILURE

После удаления строки: `You have 0 Checkstyle violations`, BUILD SUCCESS.

## Журналирование

Код пишет в `org.slf4j.Logger`. Logback выводит журнал в консоль по шаблону из `logback.xml`.

| Уровень | Где | Событие |
| --- | --- | --- |
| INFO | `RentalService` | получен запрос и бронирование оформлено |
| WARN | `RentalService` | объект уже забронирован в выбранный период |
| ERROR | `RentalService` | договор с таким номером уже существует |

Успешный сценарий виден в тесте `createsContractForAvailableProperty` и при первом вызове в `RentalApplication`. Проблемные сценарии: пересечение периодов даёт WARN, повторный номер договора даёт ERROR.

Запуск: `mvn test` или `java -jar target\rental-service-1.0-SNAPSHOT.jar`.

## Pipeline

`Jenkinsfile` ещё не отправлен в Git. После push этапы должны идти так: Checkout, Build, Static Analysis (`mvn checkstyle:check`), Test, Package, Finish.
