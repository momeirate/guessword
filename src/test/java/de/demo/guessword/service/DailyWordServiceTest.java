package de.demo.guessword.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import de.demo.guessword.persistence.Word;
import de.demo.guessword.persistence.WordRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DailyWordServiceTest {

  @Mock private WordRepository wordRepository;

  @InjectMocks private DailyWordService dailyWordService;

  @Test
  void testWordForExistingDate() {

    Word word = Mockito.mock(Word.class);
    LocalDate date = LocalDate.now();

    when(word.getLetters()).thenReturn("HALLO");
    when(wordRepository.findByUsedOn(date)).thenReturn(Optional.of(word));

    String result = dailyWordService.wordFor(date);

    assertThat(result).isEqualTo("HALLO");
    verify(wordRepository, times(1)).findByUsedOn(date);
    verify(wordRepository, never()).findRandomUnused();
  }

  @Test
  void testWordForPastDateWithoutWord() {
    LocalDate date = LocalDate.of(2000, 1, 1);

    when(wordRepository.findByUsedOn(date)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> dailyWordService.wordFor(date))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Kein Wort für diesen Tag.");

    verify(wordRepository).findByUsedOn(date);
    verify(wordRepository, never()).findRandomUnused();
  }
}
