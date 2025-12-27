package com.gestion.gestiondevisfactures;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestionDevisFacturesApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionDevisFacturesApplication.class, args);
        System.out.println("==============================================");
        System.out.println("Application démarrée avec succès!");
        System.out.println("URL: http://localhost:8080");
        System.out.println("==============================================");
    }
}
