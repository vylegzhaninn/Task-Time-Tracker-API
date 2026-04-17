# Task Time Tracker API

REST API для управления задачами и учета рабочего времени сотрудников.

## Что реализовано

- JWT-аутентификация:
  - регистрация пользователя: `POST /api/auth/register`;
  - вход пользователя: `POST /api/auth/login`.
- Управление задачами:
  - создание задачи: `POST /api/tasks`;
  - получение задачи по ID: `GET /api/tasks/{id}`;
  - изменение статуса задачи: `PATCH /api/tasks/{id}/status`.
- Учет рабочего времени:
  - создание записи времени: `POST /api/time-records`;
  - получение записей сотрудника за период: `GET /api/employees/{employeeId}/time-records?from=...&to=...`.
- Документация API: Swagger UI (`/swagger-ui/index.html`).

## Технологии

- Java 21
- Spring Boot 3
- Spring Security + JWT
- MyBatis
- PostgreSQL
- Docker / Docker Compose

## Сборка и запуск

### 1) Требования

- Установлены Java 21 и Docker (Docker Desktop).

### 2) Запуск PostgreSQL

В проекте уже есть `docker-compose.yaml` с БД:

- хост: `localhost`
- порт: `55432`
- БД: `taskdb`
- пользователь: `postgres`
- пароль: `postgres`

Запуск:

```bash
docker compose up -d
```

### 3) Сборка приложения

```bash
./mvnw clean package
```

### 4) Запуск приложения

```bash
./mvnw spring-boot:run
```

По умолчанию приложение поднимается на `http://localhost:8080`.

## Как проверить работоспособность

### Вариант 1: через тесты

```bash
./mvnw test
```

### Вариант 2: через Swagger UI

1. Откройте `http://localhost:8080/swagger-ui/index.html`.
2. Выполните `POST /api/auth/register` или `POST /api/auth/login`.
3. Нажмите **Authorize** и вставьте JWT-токен.
4. Проверьте защищенные методы (`/api/tasks`, `/api/time-records`, `/api/employees/{employeeId}/time-records`).

### Вариант 3: через готовый набор запросов

В файле `api-requests.http` есть полный сценарий:

1. Логин/регистрация.
2. Создание задачи.
3. Изменение статуса.
4. Создание записи времени.
5. Получение записей сотрудника за период.
