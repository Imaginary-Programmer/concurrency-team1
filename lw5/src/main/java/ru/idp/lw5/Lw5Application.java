package ru.idp.lw5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class Lw5Application {

    public static void main(String[] args) {
        SpringApplication.run(Lw5Application.class, args);
    }
}
