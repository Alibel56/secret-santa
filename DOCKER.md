# Secret Santa в Docker

| Сервис | Адрес по умолчанию |
| --- | --- |
| Фронтенд | http://localhost:3000 |
| API Spring Boot | http://localhost:8080 |
| Mailpit для просмотра писем | http://localhost:8025 |

## Запуск

Открой Docker Desktop. В папке с `compose.yaml` размести свой `.env` и выполни:

```powershell
docker compose up -d --build
```
