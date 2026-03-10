package com.tournament;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TournamentApplication {
    public static void main(String[] args) {
        SpringApplication.run(TournamentApplication.class, args);
    }

    @Bean
    CommandLineRunner test(PasswordEncoder encoder) {
        return args -> {
            System.out.println("Password 'password123' hash: " + encoder.encode("password123"));
        };
    }
}
