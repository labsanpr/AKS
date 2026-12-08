CREATE TABLE tutors (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    subject VARCHAR(50) NOT NULL,
    hourly_rate NUMERIC(10, 2) NOT NULL,
    experience_years INT NOT NULL
);

CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    grade INT NOT NULL,
    target_exam VARCHAR(50),
    tutor_id BIGINT REFERENCES tutors(id) ON DELETE SET NULL
);

INSERT INTO tutors (full_name, subject, hourly_rate, experience_years) VALUES
('Смирнов Алексей Петрович', 'Математика (ЕГЭ/ОГЭ)', 2500.00, 8),
('Ковалёва Елена Викторовна', 'Высшая математика', 3200.00, 12);

INSERT INTO students (full_name, grade, target_exam, tutor_id) VALUES
('Иванов Дмитрий', 11, 'ЕГЭ Профиль', 1),
('Петрова Анна', 9, 'ОГЭ', 1),
('Соколов Максим', 1, 'Матанализ (1 курс)', 2);