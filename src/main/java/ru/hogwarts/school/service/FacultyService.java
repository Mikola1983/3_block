package ru.hogwarts.school.service;

import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repositories.FacultyRepository;

import java.util.Collection;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    // создание факультета
    public Faculty createFaculty(Faculty faculty) {
        return facultyRepository.save(faculty);
    }

    // поиск факультета по Id
    public Faculty findFaculty(long id) {
        return facultyRepository.findById(id).get();
    }

    // изменение факультета
    public Faculty editFaculty(Faculty faculty) {
        return facultyRepository.save(faculty);
    }

    // удаление факультета
    public void deleteFaculty(long id) {
        facultyRepository.deleteById(id);
    }

    // получение всех факультетов
    public Collection<Faculty> getAllFaculties() {
        return facultyRepository.findAll();
    }

    // фильтрация по имени или цвету
    public Collection<Faculty> getFacultiesByNameOrColor(String name, String color) {
        if ((name == null || name.isBlank()) && (color == null || color.isBlank())) {
            return java.util.Collections.emptyList();
        }
        return facultyRepository.findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(name, color);
    }

    // студенты факультета
    public Faculty findFacultyWithStudents(Long id) {
        return facultyRepository.findById(id).orElse(null);
    }

}