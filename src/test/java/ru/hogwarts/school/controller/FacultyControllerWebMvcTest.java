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
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.FacultyService;

import java.util.Collection;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@WebMvcTest
@ExtendWith(MockitoExtension.class)
class FacultyControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private FacultyService facultyService;

    @Test
    void testCreateFaculty() throws Exception {
        Faculty mockFaculty = new Faculty();
        mockFaculty.setId(1L);
        mockFaculty.setName("Gryffindor");
        mockFaculty.setColor("Red");
        when(facultyService.createFaculty(any(Faculty.class))).thenReturn(mockFaculty);

        String facultyJson = "{\"name\":\"Gryffindor\",\"color\":\"Red\"}";

        mockMvc.perform(MockMvcRequestBuilders.post("/faculties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facultyJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Gryffindor"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.color").value("Red"));

        verify(facultyService, times(1)).createFaculty(any(Faculty.class));
    }

    @Test
    void testGetFaculty() throws Exception {
        Faculty mockFaculty = new Faculty();
        mockFaculty.setId(1L);
        mockFaculty.setName("Slytherin");
        mockFaculty.setColor("Green");
        when(facultyService.findFaculty(1L)).thenReturn(mockFaculty);

        mockMvc.perform(MockMvcRequestBuilders.get("/faculties/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Slytherin"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.color").value("Green"));
    }

    @Test
    void testGetFacultyNotFound() throws Exception {
        when(facultyService.findFaculty(999L)).thenReturn(null);

        mockMvc.perform(MockMvcRequestBuilders.get("/faculties/999"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void testUpdateFaculty() throws Exception {
        Faculty updatedFaculty = new Faculty();
        updatedFaculty.setId(1L);
        updatedFaculty.setName("Updated Gryffindor");
        updatedFaculty.setColor("Bright Red");
        when(facultyService.editFaculty(any(Faculty.class))).thenReturn(updatedFaculty);

        String updateJson = "{\"id\":1,\"name\":\"Updated Gryffindor\",\"color\":\"Bright Red\"}";

        mockMvc.perform(MockMvcRequestBuilders.put("/faculties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Updated Gryffindor"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.color").value("Bright Red"));
    }

    @Test
    void testDeleteFaculty() throws Exception {
        doNothing().when(facultyService).deleteFaculty(1L);

        mockMvc.perform(MockMvcRequestBuilders.delete("/faculties/1"))
                .andExpect(MockMvcResultMatchers.status().isOk());

        verify(facultyService, times(1)).deleteFaculty(1L);
    }

    @Test
    void testSearchFaculties() throws Exception {
        Faculty gryffindor = new Faculty();
        gryffindor.setId(1L);
        gryffindor.setName("Gryffindor");
        gryffindor.setColor("Red");

        java.util.List<Faculty> faculties = java.util.Arrays.asList(gryffindor);
        when(facultyService.getFacultiesByNameOrColor("gryff", "red")).thenReturn(faculties);

        mockMvc.perform(MockMvcRequestBuilders.get("/faculties/search")
                        .param("name", "gryff")
                        .param("color", "red"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Gryffindor"));
    }

    @Test
    void testGetStudentsByFaculty() throws Exception {
        // Создаём факультет
        Faculty facultyWithStudents = new Faculty();
        facultyWithStudents.setId(1L);
        facultyWithStudents.setName("Gryffindor");
        facultyWithStudents.setColor("Red");

        // Создаём студента
        Student student = new Student();
        student.setId(1L);
        student.setName("Harry Potter");
        student.setAge(17);

        // Получаем коллекцию студентов факультета и добавляем в неё студента
        Collection<Student> students = facultyWithStudents.getStudents();
        students.add(student);

        // Мокаем реальный метод сервиса
        when(facultyService.findFacultyWithStudents(1L)).thenReturn(facultyWithStudents);

        // Выполняем GET‑запрос для получения студентов факультета
        mockMvc.perform(MockMvcRequestBuilders.get("/faculties/1/students"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Harry Potter"));
    }
}