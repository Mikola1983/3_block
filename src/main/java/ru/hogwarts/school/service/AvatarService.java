package ru.hogwarts.school.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repositories.AvatarRepository;
import ru.hogwarts.school.repositories.StudentRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

@Service
@Transactional
public class AvatarService {

    @Value("${avatars.dir.path}")
    private String avatarsDir;

    private static final Logger logger = LoggerFactory.getLogger(AvatarService.class);
    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    @PostConstruct
    public void init() {
        logger.info("Was invoked method for initialize avatar directory");
        Path directoryPath = Paths.get(avatarsDir);
        if (!Files.exists(directoryPath)) {
            try {
                Files.createDirectories(directoryPath);
                System.out.println("Директория для аватаров создана: " + avatarsDir);
            } catch (IOException e) {
                throw new RuntimeException("Не удалось создать директорию для аватаров: " + avatarsDir, e);
            }
        } else {
            System.out.println("Директория для аватаров уже существует: " + avatarsDir);
        }
    }

    public void uploadAvatar(Long studentId, MultipartFile avatarFile) throws IOException {
        logger.info("Was invoked method for upload avatar for student with id: {}", studentId);
        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> {
                        logger.error("Student not found with id: {}", studentId);
                        throw new IllegalArgumentException("Student not found");
                    });
            Path filePath = Path.of(avatarsDir, +studentId + "." + getExtension(avatarFile.getOriginalFilename()));
            Files.createDirectories(filePath.getParent());
            Files.deleteIfExists(filePath);

            try (InputStream is = avatarFile.getInputStream();
                 OutputStream os = Files.newOutputStream(filePath, CREATE_NEW);
                 BufferedInputStream bis = new BufferedInputStream(is, 1024);
                 BufferedOutputStream bos = new BufferedOutputStream(os, 1024);

            ) {
                bis.transferTo(bos);
            }
            Avatar avatar = findAvatar(studentId);
            avatar.setStudent(student);
            avatar.setFilePath(filePath.toString());
            avatar.setFileSize(avatarFile.getSize());
            avatar.setMediaType(avatarFile.getContentType());
            avatar.setData(generateImagePreview(filePath));
            avatarRepository.save(avatar);
        } catch (IOException e) {
            logger.error("Error occurred while uploading avatar for student id: {}, error: {}", studentId, e.getMessage());
            throw e;
        }
    }

    public Avatar findAvatar(Long studentId) {
        logger.debug("Was invoked method for find avatar for student with id: {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> {
                    logger.error("Avatar not found for student id: {}", studentId);
                    throw new IllegalArgumentException("Не удалось найти аватар студента: " + studentId);
                });
    }

    private byte[] generateImagePreview(Path filePath) {
        logger.debug("Was invoked method for generate image preview for file: {}", filePath);
        try (InputStream is = Files.newInputStream(filePath);
             BufferedInputStream bis = new BufferedInputStream(is, 1024);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            BufferedImage image = ImageIO.read(bis);

            // Проверка: если изображение не прочиталось
            if (image == null) {
                logger.warn("Failed to read image: {}", filePath);
                return new byte[0]; // Возвращаем пустой массив вместо ошибки
            }

            int height = image.getHeight() * 100 / image.getWidth(); // Безопасный расчёт
            BufferedImage preview = new BufferedImage(100, height, image.getType() != 0 ? image.getType() : BufferedImage.TYPE_INT_RGB);

            Graphics2D graphics = preview.createGraphics();
            graphics.drawImage(image, 0, 0, 100, height, null);
            graphics.dispose();

            String extension = getExtension(filePath.getFileName().toString());
            ImageIO.write(preview, extension, baos);
            return baos.toByteArray();

        } catch (IOException e) {
            System.err.println("Ошибка при создании превью для: " + filePath + ", ошибка: " + e.getMessage());
            return new byte[0];
        } catch (IllegalArgumentException e) {
            System.err.println("Неподдерживаемый тип изображения: " + filePath);
            return new byte[0];
        }
    }

    private String getExtension(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }


    public byte[] getAvatarFromDatabase(Long studentId) {
        logger.debug("Was invoked method for get avatar from database for student id: {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .map(Avatar::getData)
                .orElse(null);
    }

    public byte[] getAvatarFromDirectory(Long studentId) throws IOException {
        logger.debug("Was invoked method for get avatar from directory for student id: {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .map(avatar -> {
                    File file = new File(avatar.getFilePath());
                    if (!file.exists()) {
                        return null;
                    }
                    try {
                        return Files.readAllBytes(file.toPath());
                    } catch (IOException e) {
                        return null;
                    }
                })
                .orElse(null);
    }

    public Page<Avatar> getAllAvatars(int page, int size) {
        logger.debug("Was invoked method for get all avatars, page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return avatarRepository.findAll(pageable);
    }
}
