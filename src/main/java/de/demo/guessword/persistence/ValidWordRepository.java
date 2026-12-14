package de.demo.guessword.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidWordRepository extends JpaRepository<ValidWord, Long> {
  boolean existsByLetters(String letters);
}
