package de.demo.guessword.service;

import static de.demo.guessword.service.WordNormalizer.normalize;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

public class WordNormalizerTest {

  @Test
  void testNormalize() {
    assertThat(normalize("hallo")).isEqualTo("HALLO");
  }

  @Test
  void testNormalizeUmlaut() {
    assertThat(normalize("Hören")).isEqualTo("HÖREN");
  }

  @Test
  void testNormalizeSharpS() {
    assertThat(normalize("straße")).isEqualTo("STRAẞE");
  }

  @Test
  void testNormalizeUppercase() {
    assertThat(normalize("HALLO")).isEqualTo("HALLO");
  }

  @Test
  void testNormalizeMixedCase() {
    assertThat(normalize("HaLlO")).isEqualTo("HALLO");
  }

  @Test
  void testNormalizeLeadingAndTrailingWhitespace() {
    assertThat(normalize("  hallo  ")).isEqualTo("HALLO");
  }

  @Test
  void testNormalizeEmptyString() {
    assertThat(normalize("")).isEqualTo("");
  }

  @Test
  public void testNormalizeOnlyWhitespace() {
    assertThat(normalize("   ")).isEqualTo("");
  }

  @Test
  void testNormalizeNull() {
    assertThatThrownBy(() -> normalize(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("word is null");
  }

  @Test
  void testNormalizeUmlautsAndSharpS() {
    assertThat(normalize("grüße")).isEqualTo("GRÜẞE");
  }
}
