package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.ParameterizedTypeReference;

import ru.hogwarts.school.model.Student;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentControllerTestRestTemplateTest {

    @Autowired
    private RestTemplate testRestTemplate;

    //Тест создания студента через POST‑запрос
    @Test
    void testCreateStudent() {
        Student student = new Student();
        student.setName("Harry Potter");
        student.setAge(17);
        ResponseEntity<Student> response = testRestTemplate.postForEntity(
                "/students", student, Student.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Harry Potter", response.getBody().getName());
    }

    //Тест получения студента по ID через GET‑запрос
    @Test
    void testGetStudent() {
        // Сначала создаём студента
        Student student = new Student();
        student.setName("Ron Weasley");
        student.setAge(17);
        ResponseEntity<Student> createResponse = testRestTemplate.postForEntity(
                "/students", student, Student.class);
        Long studentId = createResponse.getBody().getId();
        // Получаем по ID, используя шаблонные переменные для безопасного формирования URL
        ResponseEntity<Student> response = testRestTemplate.getForEntity(
                "/students/{id}", Student.class, studentId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Ron Weasley", response.getBody().getName());
    }

    //Тест получения несуществующего студента (ожидаем 404 Not Found)
    @Test
    void testGetStudentNotFound() {
        try {
            // Пытаемся получить студента с несуществующим ID
            ResponseEntity<Student> response = testRestTemplate.getForEntity(
                    "/students/{id}", Student.class, 99999L);
            // Если запрос не выбросил исключение, проверяем статус
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        } catch (HttpClientErrorException e) {
            // Обрабатываем случай, когда RestTemplate выбрасывает исключение при 4xx
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        }
    }

    //Тест обновления студента через PUT‑запрос
    @Test
    void testUpdateStudent() {
        // Создаём студента
        Student student = new Student();
        student.setName("Hermione Granger");
        student.setAge(16);
        ResponseEntity<Student> createResponse = testRestTemplate.postForEntity(
                "/students", student, Student.class);
        Long studentId = createResponse.getBody().getId();
        // Обновляем
        Student updatedStudent = new Student();
        updatedStudent.setId(studentId);
        updatedStudent.setName("Hermione Jean Granger");
        updatedStudent.setAge(17);
        // Отправляем PUT‑запрос для обновления, указывая ID в URL
        ResponseEntity<Student> response = testRestTemplate.exchange(
                "/students/{id}",
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updatedStudent),
                Student.class,
                studentId
        );
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Hermione Jean Granger", response.getBody().getName());
    }

    //Тест удаления студента через DELETE‑запрос
    @Test
    void testDeleteStudent() {
        // Создаём студента
        Student student = new Student();
        student.setName("Neville Longbottom");
        student.setAge(17);
        ResponseEntity<Student> createResponse = testRestTemplate.postForEntity(
                "/students", student, Student.class);
        Long studentId = createResponse.getBody().getId();
        // Удаляем студента
        ResponseEntity<Void> response = testRestTemplate.exchange(
                "/students/{id}", HttpMethod.DELETE,
                null, Void.class, studentId
        );
        assertEquals(HttpStatus.OK, response.getStatusCode());
        // Проверяем, что студент больше не существует
        try {
            ResponseEntity<Student> getResponse = testRestTemplate.getForEntity(
                    "/students/{id}", Student.class, studentId);
            assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        }
    }

    // Тест получения студентов по возрасту
    @Test
    void testGetStudentsByAge() {
        // Используем ParameterizedTypeReference для корректной десериализации коллекции
        ResponseEntity<Collection<Student>> response = testRestTemplate.exchange(
                "/students/by-age?age=17",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Collection<Student>>() {
                }
        );
        assertEquals(HttpStatus.OK, response.getStatusCode());
        // Дополнительно проверяем, что коллекция не null (на случай пустого результата)
        assertNotNull(response.getBody());
    }
}