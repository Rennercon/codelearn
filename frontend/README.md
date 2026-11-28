# CodeLearn — фронтенд

React + TypeScript + Vite, редактор кода — Monaco Editor.

```
npm install
npm run dev     # http://localhost:5173, запросы /api проксируются на http://localhost:8080
npm run build   # сборка в dist/
```

## Страницы

- `/` — список курсов
- `/login`, `/register` — вход и регистрация
- `/courses/:id` — курс, список уроков и прогресс
- `/lessons/:id` — теория урока и задания
- `/tasks/:id` — задание: редактор кода, проверка, история попыток
- `/teacher/...` — создание и редактирование курсов, уроков, заданий и тестов, результаты студентов
