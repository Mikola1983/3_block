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

    // фильтрация по цвету
    public Collection<Faculty> getFacultiesByColor(String color) {
        return facultyRepository.findByColorIgnoreCase(color);
    }
}