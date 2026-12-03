package it.h4h;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// REFACTOR correttivo approvato dal PM (issue #1): il nome della classe deve coincidere con il file.
@SpringBootApplication
public class H4HApplication {
    public static void main(String[] args) {
        SpringApplication.run(H4HApplication.class, args);
    }
}
