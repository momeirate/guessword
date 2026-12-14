package de.demo.guessword.web;

import de.demo.guessword.dto.GuessRequest;
import de.demo.guessword.dto.GuessResponse;
import de.demo.guessword.dto.LetterState;
import de.demo.guessword.exceptions.InvalidGuessException;
import de.demo.guessword.service.DailyWordService;
import de.demo.guessword.service.GuessEvaluator;
import de.demo.guessword.service.WordDictionaryService;
import de.demo.guessword.service.WordNormalizer;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class GameController {

  private static final ZoneId ZONE = ZoneId.of("Europe/Berlin");

  private final DailyWordService dailyWords;
  private final GuessEvaluator evaluator;
  private final WordDictionaryService wordDictionary;

  public GameController(
      DailyWordService dailyWords, GuessEvaluator evaluator, WordDictionaryService wordDictionary) {
    this.dailyWords = dailyWords;
    this.evaluator = evaluator;
    this.wordDictionary = wordDictionary;
  }

  @PostMapping("/games/{date}/guess")
  public GuessResponse guess(
      @PathVariable LocalDate date, @Valid @RequestBody GuessRequest request) {
    if (date.isAfter(LocalDate.now(ZONE))) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Für dieses Datum liegt noch kein Wort vor.");
    }
    String guess = WordNormalizer.normalize(request.word());
    if (!wordDictionary.validateWord(guess)) {
      throw new InvalidGuessException("Kein gültiges Wort.");
    }

    String sol = dailyWords.wordFor(date);
    List<LetterState> letterResponse = evaluator.evaluate(sol, guess);
    boolean isCorrect = guess.equals(sol);
    return new GuessResponse(letterResponse, isCorrect);
  }

  @GetMapping("/archive")
  public List<LocalDate> archive() {
    return dailyWords.archivedDates();
  }
}
