## Безопасность и логирование (Lab 4)

### Spring Security
Подключена аутентификация через Spring Security (HTTP Basic).
Пользователи хранятся в таблице `users` PostgreSQL. Пароли хешируются BCrypt.

### Правила доступа к REST API

| Эндпоинт | Метод | Роль |
|----------|-------|------|
| `/api/users/**` | GET | Все (включая анонимных) |
| `/api/orders/**` | GET | Все |
| `/api/users/**` | POST/PUT | MANAGER, ADMIN |
| `/api/orders/**` | POST/PUT | MANAGER, ADMIN |
| `/api/users/**` | DELETE | ADMIN |
| `/api/orders/**` | DELETE | ADMIN |

### Начальные пользователи (создаются автоматически)

| Email | Пароль | Роль |
|-------|--------|------|
| admin@crypto.com | admin123 | ADMIN |
| manager@crypto.com | manager123 | MANAGER |
| customer@crypto.com | customer123 | CUSTOMER |

### Логирование
Настроено через Logback (`logback-spring.xml`).
- **Консоль**: все сообщения уровня INFO и выше
- **Файл**: `logs/crypto-exchange.log` с ротацией по дням (хранение 30 дней)
- **DEBUG** для пакета `com.example.cryptoexchange`
- **INFO** для Spring Security