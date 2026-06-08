package ru.hogwarts.school.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    @Value("${server.port}")
    private String serverPort;

    @GetMapping("/port")
    public String getPort() {
        return serverPort;
    }

    //Вычисляет сумму чисел от 1 до 1_000_000.
    // Применяем parallel() для распараллеливания вычислений на нескольких ядрах CPU
    @GetMapping("/sum-optimized")
    public int getSumOptimized() {
        int n = 1_000_000;
        // Параллельный IntStream: диапазон [1; n], суммирование
        return java.util.stream.IntStream.rangeClosed(1, n)
                .parallel()
                .sum();
    }
}