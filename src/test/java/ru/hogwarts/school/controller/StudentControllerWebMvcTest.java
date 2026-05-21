package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@WebMvcTest(StudentController.class)
@ExtendWith(MockitoExtension.class)
class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private StudentService studentService;

    @Test
    void testCreateStudent() throws Exception {
        // Мокаем сервис для возврата тестового студента
        Student mockStudent = new Student();
        mockStudent.setId(1L);
        mockStudent.setName("Harry Potter");
        mockStudent.setAge(17);
        when(studentService.createStudent(any(Student.class))).thenReturn(mockStudent);

        // Формируем JSON для запроса
        String studentJson = "{\"name\":\"Harry Potter\",\"age\":17}";

        // Выполняем POST-запрос и проверяем результат
        mockMvc.perform(MockMvcRequestBuilders.post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Harry Potter"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.age").value(17));

        // Проверяем, что сервис был вызван один раз
        verify(studentService, times(1)).createStudent(any(Student.class));
    }

    @Test
    void testGetStudent() throws Exception {
        // Мокаем сервис для возврата студента по ID
        Student mockStudent = new Student();
        mockStudent.setId(1L);
        mockStudent.setName("Ron Weasley");
        mockStudent.setAge(17);
        when(studentService.findStudent(1L)).thenReturn(mockStudent);

        // Выполняем GET-запрос и проверяем результат
        mockMvc.perform(MockMvcRequestBuilders.get("/students/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Ron Weasley"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.age").value(17));
    }

    @Test
    void testGetStudentNotFound() throws Exception {
        // Мокаем сервис для возврата null (студент не найден)
        when(studentService.findStudent(999L)).thenReturn(null);

        // Выполняем GET-запрос и проверяем, что возвращается 404
        mockMvc.perform(MockMvcRequestBuilders.get("/students/999"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void testUpdateStudent() throws Exception {
        // Мокаем сервис для обновления студента
        Student updatedStudent = new Student();
        updatedStudent.setId(1L);
        updatedStudent.setName("Hermione Granger");
        updatedStudent.setAge(18);
        when(studentService.editStudent(any(Student.class))).thenReturn(updatedStudent);

        // Формируем JSON для обновления
        String updateJson = "{\"id\":1,\"name\":\"Hermione Granger\",\"age\":18}";

        // Выполняем PUT-запрос и проверяем результат
        mockMvc.perform(MockMvcRequestBuilders.put("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Hermione Granger"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.age").value(18));
    }

    @Test
    void testDeleteStudent() throws Exception {
        // Мокаем удаление студента
        doNothing().when(studentService).deleteStudent(1L);

        // Выполняем DELETE-запрос и проверяем статус 200 OK
        mockMvc.perform(MockMvcRequestBuilders.delete("/students/1"))
                .andExpect(MockMvcResultMatchers.status().isOk());

        // Проверяем, что метод удаления был вызван
        verify(studentService, times(1)).deleteStudent(1L);
    }

    @Test
    void testGetStudentsByAge() throws Exception {
        // Мокаем сервис для поиска студентов по возрасту
        Student student = new Student();
        student.setId(1L);
        student.setName("Neville Longbottom");
        student.setAge(17);

        java.util.List<Student> students = java.util.Arrays.asList(student);
        when(studentService.getStudentsByAge(17)).thenReturn(students);

        // Выполняем GET-запрос с параметром возраста
        mockMvc.perform(MockMvcRequestBuilders.get("/students/by-age")
                        .param("age", "17"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Neville Longbottom"));
    }

    @Test
    void testGetStudentsByAgeRange() throws Exception {
        // Мокаем сервис для поиска студентов в диапазоне возрастов
        Student student = new Student();
        student.setId(1L);
        student.setName("Luna Lovegood");
        student.setAge(16);

        java.util.List<Student> students = java.util.Arrays.asList(student);
        when(studentService.getStudentsByAgeMinMax(15, 18)).thenReturn(students);

        // Выполняем GET-запрос с диапазоном возрастов
        mockMvc.perform(MockMvcRequestBuilders.get("/students/by-ageBetween")
                        .param("agemin", "15")
                        .param("agemax", "18"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].age").value(16));
    }
}