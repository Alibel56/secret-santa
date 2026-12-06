# Secret Santa в Docker

Запусти Docker Desktop. Из папки проекта, где лежит `build.gradle`, выполни:

```powershell
docker compose up --build -d
```

Compose использует `APP_JWT_SECRET` из твоего текущего `.env`. Если ключа ещё нет, сгенерируй его в PowerShell и добавь результат в `.env` как значение `APP_JWT_SECRET`.

```powershell
$key = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($key)
[Convert]::ToBase64String($key)
```

| Сервис | Адрес с компьютера |
| --- | --- |
| Фронтенд | http://localhost:3000 |
| API для Postman | http://localhost:8080 |
| Mailpit | http://localhost:8025 |
| PostgreSQL | `localhost:5433` |

В PostgreSQL имя базы и пользователь — `secret_santa`, локальный пароль по умолчанию — `secret_santa_local`. Для новой базы его можно задать через `DOCKER_DB_PASSWORD` в `.env` до первого запуска. Docker создаёт отдельную базу и хранит её в томе `postgres-data`. На первом запуске база будет пустой. Для проверки зарегистрируй тестовых пользователей в API из этой базы.

Внутри Compose бэкенд подключается к `postgres:5432` и `mailpit:1025`. Настройки `DB_URL` и `MAIL_HOST` из запуска IntelliJ используются только при запуске вне Compose. Письма из Docker видны в Mailpit. Запросы к `/api/` и `/auth/` на порту 3000 проксируются к бэкенду. Существующий фронтенд содержит лендинг, а функциональность приложения можно проверять в Postman.

Если порт занят предыдущим локальным запуском, останови соответствующий процесс или задай `FRONTEND_PORT`, `BACKEND_PORT`, `MAILPIT_WEB_PORT` либо `POSTGRES_PORT` в `.env`.

Для проверки напоминаний каждую минуту добавь в `.env` строку `APP_NOTIFICATIONS_REMINDER_CRON="0 * * * * *"`, затем выполни `docker compose up -d backend`. Для теста используй группу с датой вручения на завтра.

```powershell
docker compose ps
docker compose logs -f backend mailpit
docker compose down
```

Данные PostgreSQL и письма Mailpit сохраняются после `docker compose down`.
