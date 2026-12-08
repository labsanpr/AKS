# Архитектура корпоративных систем
## Практическая работа №2 - Приложение на Spring

**Студент:** Буянов С.А
**Группа:** 6132-010402D

CRUD-приложение на Spring Boot (3 слоя):
- **Слой данных:** Spring Data JPA + Hibernate, PostgreSQL (`tutors` и `students`).
- **Бизнес-логика:** сервисы `TutorService`, `StudentService`.
- **Представление:** Spring MVC + Thymeleaf.

**Предметная область:** Репетиторы и ученики (таблицы `tutors` и `students`).

### Возможности
- Просмотр списка репетиторов (`/tutors`) и учеников (`/students`).
- Добавление, редактирование и удаление репетиторов.
- Добавление, редактирование и удаление учеников.
- Связь `Student -> Tutor` (многие-к-одному, при удалении репетитора поле `tutor_id` сбрасывается в `NULL`).
- Создание таблиц и начальное заполнение данных через SQL-скрипт (`sql/init.sql`).

### Запуск проекта
1. Создайте в PostgreSQL базу данных `tutoring_db` и выполните скрипт `sql/init.sql`.
2. В `src/main/resources/application.properties` укажите имя пользователя и пароль от PostgreSQL (`spring.datasource.username`, `spring.datasource.password`).
3. Запустите приложение (`TutoringApplication` в IDE или `./mvnw spring-boot:run` / `.\mvnw.cmd spring-boot:run`) и откройте `http://localhost:8080/tutors` или `http://localhost:8080/students`.