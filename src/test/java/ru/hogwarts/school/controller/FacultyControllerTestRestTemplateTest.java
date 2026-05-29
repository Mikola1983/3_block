package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.ParameterizedTypeReference;

import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FacultyControllerTestRestTemplateTest {

    @Autowired
    private RestTemplate testRestTemplate;

    //Тест создания факультета через POST‑запрос
    @Test
    void testCreateFaculty() {
        // Создаём объект факультета для тестирования
        Faculty faculty = new Faculty();
        faculty.setName("Gryffindor");
        faculty.setColor("Red");

        // Отправляем POST‑запрос на создание факультета
        ResponseEntity<Faculty> response = testRestTemplate.postForEntity(
                "/faculties", faculty, Faculty.class);

        // Проверяем статус ответа и данные
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Gryffindor", response.getBody().getName());
    }

    //Тест получения факультета по ID через GET‑запрос
    @Test
    void testGetFaculty() {
        // Сначала создаём факультет для тестирования
        Faculty faculty = new Faculty();
        faculty.setName("Slytherin");
        faculty.setColor("Green");
        ResponseEntity<Faculty> createResponse = testRestTemplate.postForEntity(
                "/faculties", faculty, Faculty.class);
        Long facultyId = createResponse.getBody().getId();
        // Затем получаем его по ID, используя шаблонные переменные для безопасного формирования URL
        ResponseEntity<Faculty> response = testRestTemplate.getForEntity(
                "/faculties/{id}", Faculty.class, facultyId);
        // Проверяем корректность ответа
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Slytherin", response.getBody().getName());
    }

    //Тест получения несуществующего факультета (ожидаем 404 Not Found)
    @Test
    void testGetFacultyNotFound() {
        try {
            // Пытаемся получить факультет с несуществующим ID
            ResponseEntity<Faculty> response = testRestTemplate.getForEntity(
                    "/faculties/{id}", Faculty.class, 99999L);
            // Если запрос не выбросил исключение, проверяем статус
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // Обрабатываем случай, когда RestTemplate выбрасывает исключение при 4xx
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        }
    }

    //Тест обновления факультета через PUT‑запрос
    @Test
    void testUpdateFaculty() {
        // Создаём факультет для обновления
        Faculty faculty = new Faculty();
        faculty.setName("Ravenclaw");
        faculty.setColor("Blue");
        ResponseEntity<Faculty> createResponse = testRestTemplate.postForEntity(
                "/faculties", faculty, Faculty.class);
        Long facultyId = createResponse.getBody().getId();
        // Подготавливаем обновлённые данные
        Faculty updatedFaculty = new Faculty();
        updatedFaculty.setId(facultyId);
        updatedFaculty.setName("Updated Ravenclaw");
        updatedFaculty.setColor("Light Blue");
        // Отправляем PUT‑запрос для обновления, указывая ID в URL
        ResponseEntity<Faculty> response = testRestTemplate.exchange(
                "/faculties/{id}",
                org.springframework.http.HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updatedFaculty),
                Faculty.class,
                facultyId
        );
        // Проверяем, что обновление прошло успешно
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Ravenclaw", response.getBody().getName());
    }

    //Тест удаления факультета через DELETE‑запрос
    @Test
    void testDeleteFaculty() {
        // Создаём факультет для удаления
        Faculty faculty = new Faculty();
        faculty.setName("Hufflepuff");
        faculty.setColor("Yellow");
        ResponseEntity<Faculty> createResponse = testRestTemplate.postForEntity(
                "/faculties", faculty, Faculty.class);
        Long facultyId = createResponse.getBody().getId();
        // Удаляем факультет
        ResponseEntity<Void> response = testRestTemplate.exchange(
                "/faculties/{id}", org.springframework.http.HttpMethod.DELETE,
                null, Void.class, facultyId
        );
        // Проверяем успешность удаления
        assertEquals(HttpStatus.OK, response.getStatusCode());
        // Проверяем, что факультет больше не существует
        try {
            ResponseEntity<Faculty> getResponse = testRestTemplate.getForEntity(
                    "/faculties/{id}", Faculty.class, facultyId);
            assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        }
    }

    //Тест поиска факультетов по имени (игнорируя регистр)
    @Test
    void testSearchFaculties() {
        // Создаём несколько факультетов для поиска
        Faculty gryffindor = new Faculty();
        gryffindor.setName("Gryffindor");
        gryffindor.setColor("Red");
        testRestTemplate.postForEntity("/faculties", gryffindor, Faculty.class);
        Faculty slytherin = new Faculty();
        slytherin.setName("Slytherin");
        slytherin.setColor("Green");
        testRestTemplate.postForEntity("/faculties", slytherin, Faculty.class);
        // Ищем факультеты по имени, используя ParameterizedTypeReference для корректной десериализации
        ResponseEntity<java.util.Collection<Faculty>> response = testRestTemplate.exchange(
                "/faculties/search?name=gryff",
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<java.util.Collection<Faculty>>() {
                }
        );
        // Проверяем результаты поиска
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().size() > 0);
    }

    //Тест получения студентов факультета
    @Test
    void testGetStudentsByFaculty() {
        // Создаём факультет
        Faculty faculty = new Faculty();
        faculty.setName("Test Faculty");
        faculty.setColor("Test Color");
        ResponseEntity<Faculty> facultyResponse = testRestTemplate.postForEntity(
                "/faculties", faculty, Faculty.class);
        Long facultyId = facultyResponse.getBody().getId();
        // Создаём студента и привязываем к факультету
        Student student = new Student();
        student.setName("Test Student");
        student.setAge(18);
        student.setFaculty(facultyResponse.getBody());
        testRestTemplate.postForEntity("/students", student, Student.class);
        // Получаем студентов факультета, используя ParameterizedTypeReference
        ResponseEntity<java.util.Collection<Student>> response = testRestTemplate.exchange(
                "/faculties/{facultyId}/students",
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<java.util.Collection<Student>>() {
                },
                facultyId
        );
        // Проверяем результаты
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().size() > 0);
    }
}