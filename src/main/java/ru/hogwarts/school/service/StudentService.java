package ru.hogwarts.school.service;

import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.StudentRepository;

import java.util.Collection;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final FacultyService facultyService;

    public StudentService(StudentRepository studentRepository, FacultyService facultyService) {
        this.studentRepository = studentRepository;
        this.facultyService = facultyService;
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

    // запись студента на факультет
    public Student addStudentToFaculty(Long studentId, Long facultyId) {
        // Ищем студента
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            throw new IllegalArgumentException("Студент с ID " + studentId + " не найден");
        }
        // Ищем факультет
        Faculty faculty = facultyService.findFaculty(facultyId);
        if (faculty == null) {
            throw new IllegalArgumentException("Факультет с ID " + facultyId + " не найден");
        }
        // Привязываем студента к факультету
        student.setFaculty(faculty);
        return studentRepository.save(student);
    }

    // факультет студентов
    public Student findStudentWithFaculty(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public long getTotalStudentCount() {
        return studentRepository.countAllStudents();
    }

    public double getAverageStudentAge() {
        Double averageAge = studentRepository.getAverageAge();
        return averageAge != null ? averageAge : 0.0;
    }

    public List<Student> getLastFiveStudents() {
        return studentRepository.findLastFiveStudents();
    }
}