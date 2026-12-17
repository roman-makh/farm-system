package com.farm;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * Точка запуска MVC-приложения фермерского хозяйства и автоматической конфигурации Spring.
 */
@SpringBootApplication
public class FarmSystemApplication {
    /** Создаёт объект с исходными значениями полей. */
    public FarmSystemApplication() {}

    /**
     * Запускает приложение Spring Boot.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) { SpringApplication.run(FarmSystemApplication.class, args); }
}
