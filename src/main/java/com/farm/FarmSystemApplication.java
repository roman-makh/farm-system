package com.farm;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/** Точка запуска MVC-приложения фермерского хозяйства и автоматической конфигурации Spring. */
@SpringBootApplication
public class FarmSystemApplication {
    public static void main(String[] args) { SpringApplication.run(FarmSystemApplication.class, args); }
}
