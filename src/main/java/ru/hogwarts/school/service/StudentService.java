package ru.hogwarts.school.service;

import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.StudentRepository;

import java.util.Collection;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // создание студента
    public Student createStudent(Student student) {
        return studentRepository.save(student);
    }

    // поиск студента по Id
    public Student findStudent(long id) {
        return studentRepository.findById(id).get();
    }

    // изменение студента
    public Student editStudent(Student student) {
        return studentRepository.save(student);
    }

    // удаление студента
    public void deleteStudent(long id) {
        studentRepository.deleteById(id);
    }

    // получение всех студентов
    public Collection<Student> getAllStudent() {
        return studentRepository.findAll();
    }

    // фильтрация по возрасту
    public Collection<Student> getStudentsByAge(int age) {
        return studentRepository.findByAge(age);
    }

    //
    public Collection<Student> getStudentsByAgeMinMax(int agemin, int agemax) {
        return studentRepository.findByAgeBetween(agemin, agemax);
    }

    // факультет студентов
    public Student findStudentWithFaculty(Long id) {
        return studentRepository.findById(id).orElse(null);
    }
}