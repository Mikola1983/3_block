package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.StudentRepository;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final FacultyService facultyService;
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    public StudentService(StudentRepository studentRepository, FacultyService facultyService) {
        this.studentRepository = studentRepository;
        this.facultyService = facultyService;
    }

    // создание студента
    public Student createStudent(Student student) {
        logger.info("Was invoked method for create student: {}", student.getName());
        return studentRepository.save(student);
    }

    // поиск студента по Id
    public Student findStudent(long id) {
        logger.debug("Was invoked method for find student with id: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Student not found with id: {}", id);
                    throw new IllegalArgumentException("Student not found");
                });
    }

    // изменение студента
    public Student editStudent(Student student) {
        logger.info("Was invoked method for edit student with id: {}", student.getId());
        return studentRepository.save(student);
    }

    // удаление студента
    public void deleteStudent(long id) {
        logger.warn("Was invoked method for delete student with id: {}", id);
        studentRepository.deleteById(id);
    }

    // получение всех студентов
    public Collection<Student> getAllStudent() {
        logger.debug("Was invoked method for get all students");
        return studentRepository.findAll();
    }

    // фильтрация по возрасту
    public Collection<Student> getStudentsByAge(int age) {
        logger.debug("Was invoked method for get students by age: {}", age);
        return studentRepository.findByAge(age);
    }

    //
    public Collection<Student> getStudentsByAgeMinMax(int agemin, int agemax) {
        logger.debug("Was invoked method for get students by age range: {}-{}", agemin, agemax);
        return studentRepository.findByAgeBetween(agemin, agemax);
    }

    // запись студента на факультет
    public Student addStudentToFaculty(Long studentId, Long facultyId) {
        logger.info("Was invoked method for add student with id: {} to faculty with id: {}", studentId, facultyId);
        // Ищем студента
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            logger.error("Student with ID {} not found", studentId);
            throw new IllegalArgumentException("Студент с ID " + studentId + " не найден");
        }
        // Ищем факультет
        Faculty faculty = facultyService.findFaculty(facultyId);
        if (faculty == null) {
            logger.error("Faculty with ID {} not found", facultyId);
            throw new IllegalArgumentException("Факультет с ID " + facultyId + " не найден");
        }
        // Привязываем студента к факультету
        student.setFaculty(faculty);
        return studentRepository.save(student);
    }

    // факультет студентов
    public Student findStudentWithFaculty(Long id) {
        logger.debug("Was invoked method for find student with faculty for id: {}", id);
        return studentRepository.findById(id).orElse(null);
    }

    public long getTotalStudentCount() {
        logger.debug("Was invoked method for get total student count");
        return studentRepository.countAllStudents();
    }

    public double getAverageStudentAge() {
        logger.debug("Was invoked method for get average student age");
        Double averageAge = studentRepository.getAverageAge();
        return averageAge != null ? averageAge : 0.0;
    }

    public List<Student> getLastFiveStudents() {
        logger.debug("Was invoked method for get last five students");
        return studentRepository.findLastFiveStudents();
    }

    public List<String> getNamesStartingWithA() {
        logger.debug("Was invoked method for get student names starting with 'A'");
        return studentRepository.findAll().stream()
                .map(Student::getName)                     // Извлекаем имя
                .map(String::toUpperCase)                  // Приводим к верхнему регистру
                .filter(name -> name.startsWith("A"))     // Фильтруем после toUpperCase
                .sorted()                                  // Сортируем в алфавитном порядке
                .collect(Collectors.toList());
    }

    //Возвращает средний возраст всех студентов.
    public double getAverageAgeUsingFindAll() {
        logger.debug("Was invoked method for calculate average age using findAll()");
        return studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);
    }
}