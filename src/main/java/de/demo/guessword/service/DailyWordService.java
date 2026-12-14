package de.demo.guessword.service;

import de.demo.guessword.persistence.Word;
import de.demo.guessword.persistence.WordRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DailyWordService {
  private final WordRepository wordRepository;

  public DailyWordService(WordRepository wordRepository) {
    this.wordRepository = wordRepository;
  }

  public String wordFor(LocalDate date) {
    Optional<Word> word = wordRepository.findByUsedOn(date);
    if (word.isPresent()) {
      return word.get().getLetters();
    }
    if (!date.equals(LocalDate.now(ZoneId.of("Europe/Berlin")))) {
      throw new IllegalArgumentException("Kein Wort für diesen Tag.");
    }

    Word randomWord =
        wordRepository
            .findRandomUnused()
            .orElseThrow(() -> new IllegalStateException("Keine unbenutzten Wörter mehr."));
    randomWord.setUsedOn(date);
    wordRepository.saveAndFlush(randomWord);
    return randomWord.getLetters();
  }

  public List<LocalDate> archivedDates() {
    return wordRepository.findUsedDates();
  }

  @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Berlin")
  public void setWord() {
    LocalDate now = LocalDate.now(ZoneId.of("Europe/Berlin"));
    wordFor(now);
  }
}
