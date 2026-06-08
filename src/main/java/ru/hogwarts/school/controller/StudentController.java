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
}