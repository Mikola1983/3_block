package ru.hogwarts.school.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("students")

public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        Student getstudent = studentService.findStudent(id);
        if (getstudent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentService.findStudent(id));
    }

    @PutMapping
    public ResponseEntity<Student> editStudent(@RequestBody Student student) {
        Student putstudent = studentService.editStudent(student);
        if (putstudent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentService.editStudent(student));
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    @DeleteMapping("{id}")
    public ResponseEntity deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<Collection<Student>> getAllStudent() {
        return ResponseEntity.ok(studentService.getAllStudent());
    }

    @GetMapping("/by-age")
    public ResponseEntity<Collection<Student>> getStudentsByAge(@RequestParam int age) {
        Collection<Student> students = studentService.getStudentsByAge(age);
        if (students.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(students);
    }

    @GetMapping("/by-ageBetween")
    public ResponseEntity<Collection<Student>> getStudentsByAge(@RequestParam int agemin, int agemax) {
        Collection<Student> students = studentService.getStudentsByAgeMinMax(agemin, agemax);
        if (students.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(students);
    }

    @GetMapping("{id}/faculty")
    public ResponseEntity<Faculty> getFacultyByStudent(@PathVariable Long id) {
        Student student = studentService.findStudentWithFaculty(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        Faculty faculty = student.getFaculty();
        if (faculty == null) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }
        return ResponseEntity.ok(faculty);
    }

    @PostMapping("/to_faculty")
    public ResponseEntity<Student> addStudentToFaculty(
            @RequestParam Long studentId,
            @RequestParam Long facultyId) {

        try {
            Student updatedStudent = studentService.addStudentToFaculty(studentId, facultyId);
            return ResponseEntity.ok(updatedStudent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(null);
        }
    }

    @GetMapping("/total-count")
    public ResponseEntity<Long> getTotalStudentCount() {
        long totalCount = studentService.getTotalStudentCount();
        return ResponseEntity.ok(totalCount);
    }

    @GetMapping("/average-age")
    public ResponseEntity<Double> getAverageStudentAge() {
        double averageAge = studentService.getAverageStudentAge();
        return ResponseEntity.ok(averageAge);
    }

    @GetMapping("/last-five")
    public ResponseEntity<List<Student>> getLastFiveStudents() {
        List<Student> lastFive = studentService.getLastFiveStudents();
        if (lastFive.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(lastFive);
    }

    @GetMapping("/names-starting-with-a")
    public ResponseEntity<List<String>> getNamesStartingWithA() {
        List<String> names = studentService.getNamesStartingWithA();
        if (names.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content, если нет подходящих имён
        }
        return ResponseEntity.ok(names);
    }
    @GetMapping("/average-age-using-findall")
    public ResponseEntity<Double> getAverageAgeUsingFindAll() {
        double averageAge = studentService.getAverageAgeUsingFindAll();
        return ResponseEntity.ok(averageAge);
    }

    //Эндпоинт для параллельного вывода имен студентов
    @GetMapping("/students/print-parallel")
    public ResponseEntity<String> printParallel() {
        // Получаем всех студентов
        List<Student> students = studentService.getAllStudent().stream()
                .limit(6) // Берем первых 6 студентов для демонстрации
                .toList();

        if (students.size() < 6) {
            return ResponseEntity.badRequest().body("Недостаточно студентов для демонстрации (требуется минимум 6)");
        }

        // Первые два имени выводим в основном потоке
        System.out.println("Main thread - Student 1: " + students.get(0).getName());
        System.out.println("Main thread - Student 2: " + students.get(1).getName());

        // Имена третьего и четвертого студента выводим в параллельном потоке
        Thread thread1 = new Thread(() -> {
            System.out.println("Thread 1 - Student 3: " + students.get(2).getName());
            System.out.println("Thread 1 - Student 4: " + students.get(3).getName());
        });

        // Имена пятого и шестого студента выводим в еще одном параллельном потоке
        Thread thread2 = new Thread(() -> {
            System.out.println("Thread 2 - Student 5: " + students.get(4).getName());
            System.out.println("Thread 2 - Student 6: " + students.get(5).getName());
        });

        // Запускаем потоки
        thread1.start();
        thread2.start();

        return ResponseEntity.ok("Имена студентов выводятся в консоль в параллельном режиме");
    }

    // Синхронизированный метод для вывода имени студента
    private synchronized void printName(String name) {
        System.out.println(name);
    }

    // Эндпоинт для вывода имен студентов с использованием synchronized
    @GetMapping("/students/print-synchronized")
    public ResponseEntity<String> printSynchronized() {
        // Получаем всех студентов
        List<Student> students = studentService.getAllStudent().stream()
                .limit(6) // Берем первых 6 студентов для демонстрации
                .toList();

        if (students.size() < 6) {
            return ResponseEntity.badRequest().body("Недостаточно студентов для демонстрации (требуется минимум 6)");
        }

        // Первые два имени выводим в основном потоке с использованием синхронизированного метода
        printName("Main thread - Student 1: " + students.get(0).getName());
        printName("Main thread - Student 2: " + students.get(1).getName());

        // Имена третьего и четвертого студента выводим в параллельном потоке с использованием синхронизированного метода
        Thread thread1 = new Thread(() -> {
            printName("Thread 1 - Student 3: " + students.get(2).getName());
            printName("Thread 1 - Student 4: " + students.get(3).getName());
        });

        // Имена пятого и шестого студента выводим в еще одном параллельном потоке с использованием синхронизированного метода
        Thread thread2 = new Thread(() -> {
            printName("Thread 2 - Student 5: " + students.get(4).getName());
            printName("Thread 2 - Student 6: " + students.get(5).getName());
        });

        // Запускаем потоки
        thread1.start();
        thread2.start();

        return ResponseEntity.ok("Имена студентов выводятся в консоль с использованием synchronized");
    }
}
