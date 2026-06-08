--liquibase formatted sql

--changeset nshatov:1
CREATE INDEX student_name_index ON student (name);

--changeset nshatov:2
CREATE INDEX faculty_name_color_index ON faculty (name, color);