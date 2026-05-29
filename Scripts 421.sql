-- Ограничение на возраст студента (не меньше 16 лет)
ALTER TABLE Student
ADD CONSTRAINT chk_student_age CHECK (age >= 16);

-- Уникальность и NOT NULL для имени студента
ALTER TABLE Student
ALTER COLUMN name SET NOT NULL;

ALTER TABLE Student
ADD CONSTRAINT unq_student_name UNIQUE (name);

-- Составное уникальное ограничение для названия и цвета факультета
ALTER TABLE Faculty
ADD CONSTRAINT unq_faculty_name_color UNIQUE (name, color);

-- Установка значения по умолчанию для возраста студента (20 лет)
ALTER TABLE Student
ALTER COLUMN age SET DEFAULT 20;