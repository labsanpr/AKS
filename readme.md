# Архитектура корпоративных систем
## Практическая работа №3 - REST API

**Студент:** Буянов С.А **Группа:** 6132-010402D

Продолжение предыдущей лабораторной на Spring MVC. Проект содержит исходный код на Java 21, Maven-конфигурацию, SQL для PostgreSQL, REST API и XSLT-представление.

## 1. Выбор технологии

Выбран **Spring REST**. REST-контроллеры используют бизнес-сервисы предыдущей работы, а маршруты API размещены под `/api`. Серверные страницы Thymeleaf по-прежнему доступны по `/students` и `/tutors`. Настройка XML выполняется в общем HTTP-конвертере, поэтому контроллеры возвращают Java-объекты для обоих форматов.


## 2. Модель и слои

| Слой | Реализация |
| --- | --- |
| Данные | JPA-сущности `Student` и `Tutor`, репозитории Spring Data JPA, Hibernate и PostgreSQL. |
| Бизнес-логика | `StudentService` и `TutorService` выполняют CRUD, проверяют наличие записей и управляют транзакциями. |
| Представление | REST-контроллеры, DTO для JSON и XML, Thymeleaf и XSLT. |

Один репетитор может вести нескольких учеников. Связь со стороны ученика необязательна. В запросе ученика достаточно передать `tutorId`. Ответ репетитора содержит массив `studentIds` в JSON и элементы `<studentIds><studentId>…</studentId></studentIds>` в XML. При удалении репетитора его ученики остаются в базе, а их связь с ним снимается

## 3. Контракт REST API

| Метод | Ученики | Репетиторы | Ответ при успехе |
| --- | --- | --- | --- |
| GET | `/api/students` | `/api/tutors` | `200 OK`, список |
| GET | `/api/students/{id}` | `/api/tutors/{id}` | `200 OK`, одна запись |
| POST | `/api/students` | `/api/tutors` | `201 Created`, запись и заголовок `Location` |
| PUT | `/api/students/{id}` | `/api/tutors/{id}` | `200 OK`, обновлённая запись |
| DELETE | `/api/students/{id}` | `/api/tutors/{id}` | `204 No Content` |

- `Content-Type` определяет формат тела запроса для POST и PUT. Поддерживаются `application/json` и `application/xml`.
- `Accept` определяет формат ответа независимо от формата запроса. Для выбора XML через адресную строку используйте `?format=xml`.
- PUT заменяет поля записи. Обязательные поля передаются заново. Пропущенные необязательные поля `targetExam` и `tutorId` обнуляются. Идентификатор записи берётся из URL.
- Для ученика обязательны `fullName` и положительный `grade`. Для репетитора обязательны `fullName`, `subject`, неотрицательные `hourlyRate` (до двух знаков после запятой) и `experienceYears`.
- Для отсутствующей записи или ссылки на отсутствующего репетитора возвращается `404`. Некорректное тело или поле даёт `400`. Несогласованный формат ответа даёт `406`, неподдерживаемый тип тела запроса - `415`.

JSON-списки имеют вид `{"students":[…]}` и `{"tutors":[…]}`. XML-списки используют корневые элементы `<students>` и `<tutors>` с дочерними `<student>` и `<tutor>`.

## 4-5. XSLT и инструкция в XML

Шаблон XSLT 1.0 находится в `src/main/resources/static/xsl/tutoring.xsl` и доступен по `/xsl/tutoring.xsl`. Он преобразует оба списка и обе карточки в HTML. Из списка можно открыть карточку, из карточки ученика - карточку репетитора, из карточки репетитора - карточки его учеников. На каждой странице есть ссылки на оба списка

`XmlConfiguration` регистрирует HTTP-конвертер Jackson XML. Он записывает инструкцию обработки перед корневым элементом XML, включая XML-ответы об ошибках, сформированные REST-контроллерами.

```xml
<?xml-stylesheet type="text/xsl" href="/xsl/tutoring.xsl"?>
<student><id>1</id><fullName>Дмитрий Петров</fullName><grade>11</grade><targetExam>ЕГЭ</targetExam><tutorId>1</tutorId></student>
```

| Адрес                                           | Представление                                                                                                 |
| ----------------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| `http://localhost:8080/api/students?format=xml` | XML с инструкцией `xml-stylesheet`. Браузер со встроенной поддержкой XSLT применит шаблон                     |
| `http://localhost:8080/browse/students`         | HTML, полученный преобразованием того же XML на сервере. Работает и в браузерах без встроенной поддержки XSLT |
| `http://localhost:8080/browse/tutors`           | HTML-список репетиторов из того же XSL-шаблона                                                                |

Адреса в таблице рассчитаны на запуск с корневым контекстом по умолчанию

## Запуск приложения

Для запуска нужны Java 21, Maven и PostgreSQL.

1. Для запуска создать в pgAdmin базу `tutoring_db`.
2. В Query Tool этой базы открыть и выполнить `database/schema.sql`, чтобы создать таблицы учеников и репетиторов. Если нужны тестовые записи, один раз выполнить `database/demo-data.sql`.
3. Открыть PowerShell в папке проекта, где лежит `pom.xml`, и запустить приложение:

```powershell
$env:DB_PASSWORD = Read-Host "Пароль PostgreSQL"
mvn spring-boot:run
```

По умолчанию приложение подключается к базе `tutoring_db` на `localhost:5432` под пользователем `postgres`. Если настройки отличаются, задать `DB_URL` и `DB_USER` перед запуском.

Список учеников доступен по адресу `http://localhost:8080/students`, а REST API — по адресу `http://localhost:8080/api/students`.


## Проверка и демонстрация

Примеры ниже используют синтаксис PowerShel
```Powershell
# Получить список учеников в JSON
curl.exe -i -H "Accept: application/json" "http://localhost:8080/api/students"

# Получить список учеников в XML
curl.exe -i "http://localhost:8080/api/students?format=xml"

# Создать репетитора из XML и получить запись в JSON
$tutorBody = @'
<tutor>
  <fullName>Анна Власова</fullName>
  <subject>Математика</subject>
  <hourlyRate>1500.00</hourlyRate>
  <experienceYears>5</experienceYears>
</tutor>
'@

curl.exe -i -X POST "http://localhost:8080/api/tutors" `
  -H "Content-Type: application/xml" `
  -H "Accept: application/json" `
  --data-binary $tutorBody

# Создать ученика из JSON и получить запись в XML
$studentBody = '{"fullName":"Вера Орлова","grade":11,"targetExam":"ЕГЭ"}'

curl.exe -i -X POST "http://localhost:8080/api/students" `
  -H "Content-Type: application/json" `
  -H "Accept: application/xml" `
  --data-binary $studentBody
```

Для PUT и DELETE
```Powershell
$studentUrl = "http://localhost:8080/api/students/5"

$updatedStudentBody = @'
<student>
  <fullName>Вера Орлова</fullName>
  <grade>11</grade>
  <targetExam>ЕГЭ</targetExam>
</student>
'@

curl.exe -i -X PUT $studentUrl `
  -H "Content-Type: application/xml" `
  -H "Accept: application/json" `
  --data-binary $updatedStudentBody

curl.exe -i -X DELETE $studentUrl
```
### Список учеников в HTML
![Список учеников|449](docs/screenshots/students.png)
### Ответ API в JSON
![JSON-ответ|700](docs/screenshots/students-json.png)

### Ответ API в XML с XSLT
![XML-ответ|700](docs/screenshots/students-xml.png)
