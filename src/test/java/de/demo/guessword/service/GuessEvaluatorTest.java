package de.demo.guessword.service;

import static de.demo.guessword.dto.LetterState.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import de.demo.guessword.dto.LetterState;
import java.util.List;
import org.junit.jupiter.api.Test;

class GuessEvaluatorTest {

  private final GuessEvaluator evaluator = new GuessEvaluator();

  private List<LetterState> eval(String solution, String guess) {
    return evaluator.evaluate(solution, guess);
  }

  @Test
  void allCorrect() {
    assertThat(eval("MUSIK", "MUSIK")).containsExactly(CORRECT, CORRECT, CORRECT, CORRECT, CORRECT);
  }

  @Test
  void noLetterContained() {
    assertThat(eval("MUSIK", "ABEND")).containsExactly(ABSENT, ABSENT, ABSENT, ABSENT, ABSENT);
  }

  @Test
  void allLettersContainedButWrongPlace() {
    assertThat(eval("MUSIK", "KIMSU")).containsExactly(PRESENT, PRESENT, PRESENT, PRESENT, PRESENT);
  }

  @Test
  void mixedResult() {
    assertThat(eval("MUSIK", "MASKE")).containsExactly(CORRECT, ABSENT, CORRECT, PRESENT, ABSENT);
  }

  @Test
  void guessHasMoreOfALetterThanSolution() {
    // Lösung hat nur ein E, der Tipp fünf
    assertThat(eval("ABEND", "EEEEE")).containsExactly(ABSENT, ABSENT, CORRECT, ABSENT, ABSENT);
  }

  @Test
  void greenLaterInWordTakesPriorityOverEarlierYellow() {
    // Lösung ABBEY, Tipp BOBBY: das dritte B ist grün, das erste gelb, das vierte bleibt grau
    assertThat(eval("ABBEY", "BOBBY")).containsExactly(PRESENT, ABSENT, CORRECT, ABSENT, CORRECT);
  }

  @Test
  void duplicateLettersBothPresentInSolution() {
    // Lösung ABBEY hat zwei B, der Tipp BBXXX auch
    assertThat(eval("ABBEY", "BBXXX")).containsExactly(PRESENT, CORRECT, ABSENT, ABSENT, ABSENT);
  }

  @Test
  void umlautIsMatchedAsItsOwnLetter() {
    assertThat(eval("MÄUSE", "MÄUSE")).containsExactly(CORRECT, CORRECT, CORRECT, CORRECT, CORRECT);
  }

  @Test
  void umlautIsNotTheSameAsPlainLetter() {
    assertThat(eval("MÄUSE", "MAUSE")).containsExactly(CORRECT, ABSENT, CORRECT, CORRECT, CORRECT);
  }

  @Test
  void differentLengthIsRejected() {
    assertThatThrownBy(() -> eval("MUSIK", "MUS")).isInstanceOf(IllegalArgumentException.class);
  }
}
