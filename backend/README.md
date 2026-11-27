# CodeLearn — бэкенд

Серверная часть веб-платформы для обучения программированию (курсовая работа).

Стек: Java 21, Spring Boot 3, Spring Security + JWT, PostgreSQL, Flyway. Проверка решений на Python в Docker.

## Запуск

Быстрый запуск без PostgreSQL и Docker (база в памяти, код запускается локальным `python3` — только для отладки):

```
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Обычный запуск:

```
docker compose up -d          # PostgreSQL
docker pull python:3.12-alpine
mvn spring-boot:run
```

## API

| Метод | Путь | Кто | Описание |
|---|---|---|---|
| POST | /api/auth/register | все | регистрация (role: STUDENT / TEACHER) |
| POST | /api/auth/login | все | вход, возвращает JWT |
| GET | /api/auth/me | авторизованный | текущий пользователь |
| GET | /api/courses | все | список курсов |
| GET | /api/courses/{id} | все | курс со списком уроков |
| POST / PUT / DELETE | /api/courses, /api/courses/{id} | преподаватель | управление курсами |
| GET | /api/lessons/{id} | авторизованный | урок с теорией и заданиями |
| POST | /api/courses/{id}/lessons | преподаватель | добавить урок |
| PUT / DELETE | /api/lessons/{id} | преподаватель | изменить / удалить урок |
| GET | /api/tasks/{id} | авторизованный | задание |
| POST | /api/lessons/{id}/tasks | преподаватель | добавить задание |
| PUT / DELETE | /api/tasks/{id} | преподаватель | изменить / удалить задание |
| GET / POST | /api/tasks/{id}/tests | преподаватель | тесты задания |
| DELETE | /api/tests/{id} | преподаватель | удалить тест |
| POST | /api/tasks/{id}/submissions | авторизованный | отправить решение на проверку |
| GET | /api/tasks/{id}/submissions | авторизованный | мои попытки |
| GET | /api/courses/{id}/progress | авторизованный | мой прогресс по курсу |
| GET | /api/courses/{id}/results | преподаватель | результаты студентов курса |

Токен передаётся в заголовке `Authorization: Bearer <token>`.

## Запуск кода

Каждый запуск решения — отдельный контейнер `python:3.12-alpine`, который удаляется после выполнения:
нет сети (`--network none`), ограничены память, процессор и число процессов, пользователь nobody,
файловая система только для чтения, лимит времени выполнения и размера вывода.
Одновременно выполняется не больше `app.runner.max-parallel` проверок.
