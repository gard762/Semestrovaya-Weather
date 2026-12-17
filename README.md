## База данных

Используется H2 (файл `data/weather.mv.db`, создаётся автоматически при первом запуске).

```mermaid
erDiagram
    CITIES ||--o{ CITY_SELECTIONS : "выбирается"
    CITIES {
        bigint id PK
        varchar name
        varchar country
        varchar state
        double lat
        double lon
    }
    CITY_SELECTIONS {
        bigint id PK
        bigint city_id FK
        timestamp selected_at
    }
```

### Создание БД вручную

```bash
java -cp "<путь до h2-2.2.224.jar>" \
  org.h2.tools.RunScript \
  -url "jdbc:h2:./data/weather" \
  -user sa \
  -password "" \
  -script "src/main/resources/db/schema.sql"
```

## Настройка

1. Зарегистрируйтесь на https://openweathermap.org и создайте API-ключ (активируется до 2 часов).
2. Скопируйте `.env.example` в `.env` и впишите ключ:
   ```
   OWM_API_KEY=ваш_ключ
   DB_USER=sa
   DB_PASSWORD=
   ```
3. Остальные параметры (адрес API, язык, таймаут, путь к БД) лежат в `src/main/resources/application.properties`.

## Особенности прогноза

Бесплатный тариф даёт прогноз с шагом 3 часа на 5 суток, поэтому дневные значения
(мин/макс, осадки) вычисляются агрегацией. Последний день прогноза может быть неполным.