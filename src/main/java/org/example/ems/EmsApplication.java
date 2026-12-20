package org.example.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmsApplication.class, args);
        System.out.println("DB_HOST = " + System.getenv("DB_HOST"));
        System.out.println("DB_PORT = " + System.getenv("DB_PORT"));
        System.out.println("DB_NAME = " + System.getenv("DB_NAME"));
        System.out.println("DB_USERNAME = " + System.getenv("DB_USERNAME"));
        System.out.println("DB_PASSWORD configured = "
                + (System.getenv("DB_PASSWORD") != null));
    }

}