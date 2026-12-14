package de.demo.guessword;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GuessWordApplication {

  public static void main(String[] args) {
    SpringApplication.run(GuessWordApplication.class, args);
  }
}
