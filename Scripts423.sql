-- Запрос 1: Студенты школы Хогвартс с названиями факультетов
SELECT
    s.name AS student_name,
    s.age AS student_age,
    f.name AS faculty_name
FROM Student s
LEFT JOIN Faculty f ON s.faculty_id = f.id;

-- Запрос 2: Студенты, у которых есть аватарки
SELECT
    s.name AS student_name,
    s.age AS student_age
FROM Student s
INNER JOIN Avatar a ON s.id = a.student_id;