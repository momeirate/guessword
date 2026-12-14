package de.demo.guessword.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WordRepository extends JpaRepository<Word, Long> {

  Optional<Word> findByUsedOn(LocalDate date);

  @Query(
      value = "SELECT * FROM word WHERE used_on IS NULL ORDER BY RANDOM() LIMIT 1",
      nativeQuery = true)
  Optional<Word> findRandomUnused();

  @Query(value = "SELECT used_on FROM word WHERE used_on IS NOT NULL", nativeQuery = true)
  List<LocalDate> findUsedDates();
}
