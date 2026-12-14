package de.demo.guessword.service;

import de.demo.guessword.persistence.ValidWordRepository;
import org.springframework.stereotype.Service;

@Service
public class WordDictionaryService {
  private final ValidWordRepository validWordRepository;

  public WordDictionaryService(ValidWordRepository wordRepository) {
    this.validWordRepository = wordRepository;
  }

  public boolean validateWord(String word) {
    return validWordRepository.existsByLetters(word);
  }
}
