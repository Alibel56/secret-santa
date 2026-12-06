# Запуск Secret Santa

## Docker

1. В корне проекта сохраните текущий `.env`. Для первого запуска скопируйте `.env.example` в `.env` и укажите свои значения `DB_URL`, `DB_USER_NAME`, `DB_PASSWORD` и `APP_JWT_SECRET`. Для PostgreSQL используйте JDBC-адрес, доступный **из контейнера**. Если вы уже подключили Supabase, оставьте его JDBC-адрес и настройки SSL.
2. Запустите Docker Desktop. Из папки с `compose.yaml` выполните:

   ```sh
   docker compose up --build
   ```

| Сервис | Адрес по умолчанию |
| --- | --- |
| Приложение | http://localhost:3000 |
| Spring Boot для Postman | http://localhost:8080 |
| Mailpit | http://localhost:8025 |

Compose подключается к базе из `.env` и запускает Mailpit. При пустых `MAIL_HOST` и `MAIL_PORT` почта отправляется в Mailpit. Для доставки в реальный почтовый ящик используйте параметры своего SMTP в `.env`. В Mailpit откройте письмо о регистрации, скопируйте одноразовый код и введите его вместе с паролем на экране подтверждения.

Nginx отправляет запросы к `/api`, `/auth` и `/users` в сервис `backend:8080`. Браузер работает с одним источником, поэтому для этого запуска дополнительные правила CORS не требуются.

Если JWT-ключа ещё нет, сгенерируйте 32 случайных байта и закодируйте их в Base64. Например, в PowerShell:

```powershell
$key = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($key)
[Convert]::ToBase64String($key)
```

Порты на компьютере можно переопределить через `FRONTEND_PORT`, `BACKEND_PORT` и `MAILPIT_WEB_PORT`. Для диагностики:

```sh
docker compose ps
docker compose logs -f backend mailpit
docker compose down
```

Письма Mailpit сохраняются в томе `mailpit-data`. Данные PostgreSQL сохраняются на стороне подключённой базы. При проверке с чистого листа используйте отдельную базу.

## Локальная разработка

Настройте подключение к PostgreSQL и SMTP в корневом `.env`. Запустите backend через IntelliJ или через Gradle с JDK 21:

```sh
./gradlew bootRun
```

В Windows используйте `gradlew.bat bootRun`. В отдельном терминале:

```sh
cd frontend
npm ci
npm run dev
```

Откройте адрес Vite, обычно http://localhost:5173. При запуске Spring Boot на другом порту укажите `DEV_API_TARGET=http://localhost:<порт>` в `frontend/.env.local` и перезапустите Vite.

`VITE_API_BASE_URL` по умолчанию пустой, запросы идут через прокси Vite или Nginx. При отдельной сборке можно указать публичный префикс API. Значение включается в клиентскую сборку и не должно содержать секреты. Если API размещён на другом домене, потребуется разрешить CORS на стороне этой установки с точным источником frontend.

Проверка сборок:

```sh
./gradlew test bootJar
cd frontend
npm run lint
npm run build
```

Существующие тесты Spring включаются переменной `TEST_DB_URL`. Для прогона также задайте `TEST_DB_USER` и `TEST_DB_PASSWORD`, если они требуются. Используйте отдельную тестовую базу с правом создания схем. Тесты создают и удаляют свою схему.
