package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repositories.FacultyRepository;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    // создание факультета
    public Faculty createFaculty(Faculty faculty) {
        logger.info("Was invoked method for create faculty: {}", faculty.getName());
        return facultyRepository.save(faculty);
    }

    // поиск факультета по Id
    public Faculty findFaculty(long id) {
        logger.debug("Was invoked method for find faculty with id: {}", id);
        return facultyRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Faculty not found with id: {}", id);
                    throw new IllegalArgumentException("Faculty not found");
                });
    }

    // изменение факультета
    public Faculty editFaculty(Faculty faculty) {
        logger.info("Was invoked method for edit faculty with id: {}", faculty.getId());
        return facultyRepository.save(faculty);
    }

    // удаление факультета
    public void deleteFaculty(long id) {
        logger.warn("Was invoked method for delete faculty with id: {}", id);
        facultyRepository.deleteById(id);
    }

    // получение всех факультетов
    public Collection<Faculty> getAllFaculties() {
        logger.debug("Was invoked method for get all faculties");
        return facultyRepository.findAll();
    }

    // фильтрация по имени или цвету
    public Collection<Faculty> getFacultiesByNameOrColor(String name, String color) {
        logger.debug("Was invoked method for get faculties by name: {} or color: {}", name, color);
        if ((name == null || name.isBlank()) && (color == null || color.isBlank())) {
            return java.util.Collections.emptyList();
        }
        return facultyRepository.findByNameContainingIgnoreCaseOrColorContainingIgnoreCase(name, color);
    }

    // студенты факультета
    public Faculty findFacultyWithStudents(Long id) {
        logger.debug("Was invoked method for find faculty with students for id: {}", id);
        return facultyRepository.findById(id).orElse(null);
    }

    //Возвращает название самого длинного факультета.
    //Если факультетов нет — возвращает пустую строку.
    public String getLongestFacultyName() {
        logger.debug("Was invoked method for find longest faculty name");
        Optional<String> longestName = facultyRepository.findAll().stream()
                .map(Faculty::getName)
                .max(Comparator.comparingInt(String::length));

        return longestName.orElse("");
    }
}