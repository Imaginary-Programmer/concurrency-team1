# Потокобезопасный склад

Spring Boot REST API для учёта партий товара. Все данные хранятся в памяти,
изменяемые структуры защищены от гонок.

## Запуск

```bash
./mvnw spring-boot:run
```

Тесты:

```bash
./mvnw test
```

## API

| Метод | Endpoint | Параметры | Ответ |
|---|---|---|---|
| POST | `/batches` | JSON `{"productName":"Молоко","quantity":100}` | 201 + партия |
| GET | `/batches/{id}` | — | 200 + партия |
| GET | `/batches` | `?productName=...` (необязательно) | 200 + активные партии |
| POST | `/batches/{id}/sell` | `?quantity=5` | 200 + партия или 409 |
| POST | `/batches/expire-check` | — | 200 + `{"expired":N}` |

Ошибки: 404 — партия не найдена, 409 — продажа невозможна (нет остатка,
просрочена, уже списана), 400 — неверные входные данные.

## Синхронизация

Выбран вариант A: `synchronized` по объекту конкретной партии в
`WarehouseService.sell()` и `WarehouseService.expireOutdated()`. Один и тот же
экземпляр `Batch` хранится в `ConcurrentHashMap`, поэтому блокировка защищает
именно эту партию, а продажи разных партий выполняются параллельно.
Чтения (`get`, `listActive`) также делают снимок состояния под блокировкой
партии, чтобы не читать поля во время их изменения.

Идентификаторы выдаются через `AtomicLong`, хранилище — `ConcurrentHashMap`.
Дедлоков нет: одновременно захватывается не более одной блокировки.

Фоновая задача `ExpirationScheduler` вызывает тот же метод `expireOutdated()`
раз в 5 секунд; `POST /batches/expire-check` — ручной вызов для тестов.

## Нагрузочный тест

`ConcurrencyTest`:
- 50 потоков по 100 продаж по 1 штуке из партии на 1000;
- одновременно проверяется инвариант `продано + остаток == 1000`;
- отдельный тест запускает продажи одновременно с `expire-check` и проверяет,
  что количество не становится отрицательным, а просроченная партия имеет
  остаток 0.

Результат на текущей реализации: 1000 успешных продаж, 4000 ответов 409,
итоговый остаток 0, `status = SOLD_OUT`.

На наивной реализации (проверка и изменение `quantity` без блокировки) тот же
тест падает на `assertEquals(1000, successful + finalQuantity)`. Фактический
прогон наивной версии: `successful = 5000`, `finalQuantity = 719`,
`5000 + 719 = 5719 != 1000` — продажи теряются из-за гонки check-then-act.

## Работа
- Посмотреть все партии - В браузере открываем http://localhost:8080/batches
- Создать партию
```js
await fetch('/batches', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ productName: 'Milk', quantity: 100 })
}).then(r => r.json())
```
- Продать 5 штук
```js
await fetch('/batches/1/sell?quantity=5', { method: 'POST' }).then(r => r.json())
```
- Проверить 409 — попробовать продать больше, чем есть
```js
const r = await fetch('/batches/1/sell?quantity=1000', { method: 'POST' });
console.log(r.status, await r.text());
```
- Проверить партию
```js
await fetch('/batches/1').then(r => r.json())
```
- Проверка просроченных партий
```js
await fetch('/batches/expire-check', { method: 'POST' }).then(r => r.json())
```


