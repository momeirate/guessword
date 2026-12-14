package de.demo.guessword.service;

import de.demo.guessword.dto.LetterState;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GuessEvaluator {
  public List<LetterState> evaluate(String solution, String guess) {
    if (solution.length() != guess.length()) {
      throw new IllegalArgumentException();
    }

    List<LetterState> answer =
        new ArrayList<>(
            List.of(
                LetterState.ABSENT,
                LetterState.ABSENT,
                LetterState.ABSENT,
                LetterState.ABSENT,
                LetterState.ABSENT));
    boolean[] used = new boolean[solution.length()];

    // First run: mark correct
    for (int i = 0; i < solution.length(); i++) {
      char g = guess.charAt(i);
      char s = solution.charAt(i);

      if (g == s) {
        answer.set(i, LetterState.CORRECT);
        used[i] = true;
      }
    }

    // Second run: mark present
    for (int i = 0; i < guess.length(); i++) {
      char g = guess.charAt(i);

      if (answer.get(i) == LetterState.CORRECT) continue;

      for (int j = 0; j < guess.length(); j++) {
        if (solution.charAt(j) == g && !used[j]) {
          answer.set(i, LetterState.PRESENT);
          used[j] = true;
          break;
        }
      }
    }
    return answer;
  }
}
