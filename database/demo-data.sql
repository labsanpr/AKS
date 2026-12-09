-- Запускать один раз после schema.sql для демонстрационной базы.
BEGIN;
WITH new_tutor AS (
    INSERT INTO tutors (full_name, subject, hourly_rate, experience_years)
    VALUES ('Анна Иванова', 'Математика', 1500.00, 5)
    RETURNING id
)
INSERT INTO students (full_name, grade, target_exam, tutor_id)
SELECT 'Дмитрий Петров', 11, 'ЕГЭ', id FROM new_tutor;

WITH new_tutor AS (
    INSERT INTO tutors (full_name, subject, hourly_rate, experience_years)
    VALUES ('Олег Смирнов', 'Физика', 1700.00, 8)
    RETURNING id
)
INSERT INTO students (full_name, grade, target_exam, tutor_id)
SELECT 'Мария Кузнецова', 9, 'ОГЭ', id FROM new_tutor;

INSERT INTO students (full_name, grade, target_exam)
VALUES ('Алексей Волков', 10, 'ЕГЭ');
COMMIT;
