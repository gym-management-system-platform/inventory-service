# inventory-service

Сервис **остатков и резервирования**: учёт `available` / `reserved` по товару, реакция на события заказа из Kafka и публикация исходящих событий через **transactional outbox**. Дополнительно — REST для администрирования справочника складских остатков.

## Роль в системе

- Вход: топики с событиями заказа (создание, компенсация). По созданию заказа выполняется идемпотентная попытка резерва: при достаточном остатке уменьшается `available`, увеличивается `reserved`, создаётся строка в `inventory_reservation` с привязкой к `saga_id`, в outbox пишется успех резерва. При нехватке товара или отсутствии позиции — событие об ошибке резерва в outbox.
- По компенсации заказа: по `saga_id` находится резерв, остатки возвращаются, резерв удаляется, в outbox — событие освобождения.

Исходящие сообщения читает планировщик и отправляет в Kafka; формат payload задаётся доменными DTO событий.

## API (`/inventory`)

| Метод | Путь | Назначение |
|--------|------|------------|
| GET | `/inventory` | Список всех позиций инвентаря. |
| GET | `/inventory/{productId}` | Одна позиция по UUID товара; отсутствие — 404 (`InventoryNotFoundException`). |
| POST | `/inventory` | Создание позиции; конфликт, если `productId` уже занят. |
| PUT | `/inventory/{productId}` | Обновление `available` и `reserved`. |
| DELETE | `/inventory/{productId}` | Удаление позиции. |

Ошибки домена инвентаря (например, «не найдено») обрабатываются локальным `@RestControllerAdvice` в том же формате, что и глобальный стартер, при подключённом `global-exception-starter`.

Springdoc: UI на порту приложения.

## Таблицы (Liquibase)

### `inventory`

Снимок остатков по товару. PK — `product_id` (UUID).

| Поле | Тип | Назначение |
|------|-----|------------|
| `product_id` | UUID | Идентификатор товара (первичный ключ). |
| `available` | INT, default 0 | Свободно к продаже. |
| `reserved` | INT, default 0 | Зарезервировано под незавершённые заказы. |
| `updated_at` | TIMESTAMPTZ | Время последнего изменения строки. |

### `inventory_reservation`

Фиксация резерва по саге для последующего освобождения или аудита.

| Поле | Тип | Назначение |
|------|-----|------------|
| `id` | UUID | Первичный ключ резерва. |
| `saga_id` | VARCHAR(100) | Связь с сагой заказа. |
| `product_id` | UUID | Товар. |
| `quantity` | INT | Зарезервированное количество. |
| `created_at` | TIMESTAMPTZ | Время создания резерва. |

### `inventory_outbox_event`

Очередь исходящих сообщений в Kafka (аналогично заказу: тип события, JSON payload, флаги обработки и повторов).

| Поле | Тип | Назначение |
|------|-----|------------|
| `id` | UUID | Ключ записи. |
| `aggregate_type`, `aggregate_id` | VARCHAR | Агрегат (часто товар или сага в строковом виде). |
| `event_type` | VARCHAR | Дискриминатор события. |
| `payload` | JSONB | Тело для брокера. |
| `saga_id` | VARCHAR(100) | Корреляция. |
| `processed` | BOOLEAN, default false | Отправлено ли в Kafka. |
| `retry_count`, `last_error` | INT, VARCHAR | Повторы при сбоях. |
| `created_at`, `processed_at` | TIMESTAMPTZ | Временные метки. |

## Сценарии в терминах данных

1. **Order created:** если резерва с таким `saga_id` ещё нет, и товар найден, и `available` достаточно — обновление `inventory`, insert в `inventory_reservation`, insert в `inventory_outbox_event` с успехом; всё в одной транзакции.
2. **Товар не найден или мало остатка:** без изменения остатков — только outbox с причиной ошибки резерва.
3. **Order compensated:** по `saga_id` читается резерв, откатываются цифры в `inventory`, удаляется резерв, пишется outbox об освобождении.

## Технологии

Spring Boot 3, WebFlux, R2DBC PostgreSQL, Liquibase, Kafka, `kafka-starter`, `global-exception-starter`, MapStruct, Springdoc.
