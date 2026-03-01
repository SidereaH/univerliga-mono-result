# univerliga-feedback-service

Production-grade MVP микросервис обратной связи сотрудник->сотрудник с контекстом, полярными тегами, антиспам-ограничениями, анонимностью и raw-режимом для HR/ADMIN.

## Stack
- Java 21
- Spring Boot 3.3
- Spring Web, Security OAuth2 JWT Resource Server
- Spring Data JPA + PostgreSQL
- Flyway
- springdoc OpenAPI + Swagger UI
- Keycloak (real JWT)
- Maven

## Run
```bash
docker compose up --build
```

Сервисы:
- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Keycloak: `http://localhost:8081`

## Keycloak realm
- realm: `univerliga`
- client: `univerliga-feedback` (confidential)
- secret: `feedback-secret`
- roles: `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_HR`, `ROLE_EMPLOYEE`
- users/passwords:
  - `admin/admin`
  - `manager/manager`
  - `hr/hr`
  - `employee/employee`

## Get token (password grant)
```bash
curl -s -X POST 'http://localhost:8081/realms/univerliga/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=univerliga-feedback' \
  -d 'client_secret=feedback-secret' \
  -d 'username=employee' \
  -d 'password=employee'
```

Сохраните `access_token` в `TOKEN`.

## API examples

### 0) System version
```bash
curl -s http://localhost:8080/api/v1/system/version
```

### 1) Categories
```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/feedback/categories
```

### 1.1) Create category (HR/ADMIN)
```bash
curl -s -X POST http://localhost:8080/api/v1/feedback/categories \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"id":"cat_new","name":"Новая категория","active":true}'
```

### 1.2) Create subcategory (HR/ADMIN)
```bash
curl -s -X POST http://localhost:8080/api/v1/feedback/categories/cat_new/subcategories \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"id":"sub_new","name":"Сильная поддержка","polarity":"POSITIVE","active":true}'
```

### 1.3) Patch subcategory (HR/ADMIN)
```bash
curl -s -X PATCH http://localhost:8080/api/v1/feedback/subcategories/sub_new \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Обновленное имя","active":true}'
```

### 2) Create review
```bash
curl -s -X POST http://localhost:8080/api/v1/feedback \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -H "X-Request-Id: req-123" \
  -d '{
    "targetPersonId":"p_11",
    "contextType":"TASK",
    "contextRef":"task_1",
    "rating":5,
    "tagIds":["sub_communication_good"],
    "comment":"Отличная коммуникация"
  }'
```

### 3) Update review
```bash
curl -s -X PUT http://localhost:8080/api/v1/feedback/{reviewId} \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{
    "rating":2,
    "sentiment":"NEGATIVE",
    "tagIds":["sub_deadlines_fail"],
    "comment":"Есть проблемы со сроками"
  }'
```

### 4) My reviews
```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feedback/my?page=1&size=20&contextType=TASK&contextRef=task_1"
```

### 5) Inbox
```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feedback/inbox?page=1&size=20"
```

### 6) Raw (HR/ADMIN only)
```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feedback/raw?page=1&size=20&targetPersonId=p_11"
```

### Optional delete (soft)
```bash
curl -s -X DELETE -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/feedback/{reviewId}
```

## Domain rules
- Контекст обязателен: `contextType + contextRef` в каждом отзыве.
- Уникальность и антиспам: уникальная комбинация `(authorPersonId, targetPersonId, contextType, contextRef)` для `deleted=false`.
- При дубле: `409 CONFLICT`, `error.code=DUPLICATE_REVIEW`, в `details` возвращается `existingReviewId`.
- Анонимность: `authorPersonId` всегда хранится в БД, но скрыт во всех обычных endpoint (`visibility.authorHidden=true`).
- `authorPersonId` виден только в `/api/v1/feedback/raw`.
- Теги: `tagIds` строго `1..3`, все теги должны существовать и быть `active=true`.
- Полярность тегов: у подкатегории есть `polarity=POSITIVE|NEGATIVE`.
- `sentiment` логика:
  - если явно передан, используем его;
  - если не передан и есть `rating`: `>=4 => POSITIVE`, `<=2 => NEGATIVE`, `3 => VALIDATION_ERROR`;
  - если rating нет: все теги POSITIVE => POSITIVE, все NEGATIVE => NEGATIVE, смешанные => VALIDATION_ERROR.

## ENV
- `FEEDBACK_DB_URL`
- `FEEDBACK_DB_USER`
- `FEEDBACK_DB_PASSWORD`
- `RABBIT_HOST`
- `RABBIT_PORT`
- `RABBIT_USER`
- `RABBIT_PASS`
- `APP_MESSAGING_ENABLED`
- `APP_MESSAGING_EXCHANGE` (default `univerliga.feedback.events`)
- `KEYCLOAK_ISSUER_URI`
- `APP_MODE=dev|prod`

## Published events (for analytics ingestion)
- Routing keys:
  - `feedback.review.created`
  - `feedback.review.updated`
  - `feedback.review.deleted`
- Envelope:
```json
{
  "eventId":"uuid",
  "type":"FeedbackCreated",
  "occurredAt":"ISO-8601",
  "source":"feedback-service",
  "payload":{
    "feedbackId":"rev_x",
    "authorPersonId":"p_1",
    "targetPersonId":"p_2",
    "targetName":"p_2",
    "departmentId":"d_1",
    "teamId":"t_2",
    "categoryId":"cat_communication",
    "categoryName":"Коммуникация",
    "subcategoryId":"sub_communication_good",
    "subcategoryName":"Доброжелательная коммуникация",
    "rating":5,
    "feedbackDate":"2026-03-01"
  }
}
```

## Tests
Покрыты сценарии:
- duplicate review -> 409
- employee не может вызвать `/raw` -> 403
- create review сохраняет `authorPersonId`, но скрывает его в обычном ответе
