package de.demo.guessword.service;

import java.text.Normalizer;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class WordNormalizer {

  public static String normalize(String word) {
    if (word == null) {
      throw new NullPointerException("word is null");
    }

    String result = word.trim();

    result =
        Normalizer.normalize(
            result.replace("ß", "ẞ").toUpperCase(Locale.GERMAN), Normalizer.Form.NFC);

    return result;
  }
}
