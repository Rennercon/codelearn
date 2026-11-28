# CodeLearn

Интерактивная веб-платформа для обучения программированию (курсовая работа, USM).

- [backend](backend/) — серверная часть: Java 21, Spring Boot, PostgreSQL
- [frontend](frontend/) — интерфейс: React, TypeScript, Monaco Editor
- [DEPLOY.md](DEPLOY.md) — запуск на сервере (AWS / Windows) через Docker Compose

## Быстрый запуск для разработки

1. Бэкенд без PostgreSQL и Docker (база в памяти):

   ```
   cd backend
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

2. Фронтенд:

   ```
   cd frontend
   npm install
   npm run dev
   ```

3. Открыть http://localhost:5173
