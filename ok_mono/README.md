# Помічник ОК

Веб-помічник для підрахунку доходів з довідок ОК-5 та ОК-7 (Пенсійний фонд України).

Завантажуєш PDF — отримуєш ПІБ, суму "Усього за рік" по кожному року, загальну суму і суму мінус довільний відсоток.

## Запуск локально

Потрібна Java 21.

```bash
./gradlew bootRun
```

Відкрити http://localhost:8080

## Тести

```bash
./gradlew test
```

Тест парсера ганяється на реальному прикладі PDF з `src/test/resources/fixtures/`.

## Docker

```bash
docker build -t ok-mono .
docker run -p 8080:8080 ok-mono
```

## API

```
POST /api/parse
Content-Type: multipart/form-data
file: <PDF>

200 OK:
{
  "fullName": "ТІТОВ КИРИЛО ГЕОРГІЙОВИЧ",
  "yearTotals": [
    { "year": 2018, "amount": 1560.00 },
    ...
  ],
  "totalSum": 461393.86
}
```

## Деплой (Render.com)

1. Push у GitHub.
2. Render → New Web Service → підключити репо.
3. Runtime: Docker (з Dockerfile).
4. Free plan — деплой автоматично при push.

## Приватність

Дані не зберігаються. PDF обробляється в пам'яті та одразу відкидається. Немає бази даних, немає логів контенту.