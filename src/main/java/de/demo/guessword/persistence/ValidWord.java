package de.demo.guessword.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "valid_word")
public class ValidWord {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;

  private String letters;

  protected ValidWord() {}

  public ValidWord(long id, String letters) {
    this.id = id;
    this.letters = letters;
  }

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public String getLetters() {
    return letters;
  }

  public void setLetters(String letters) {
    this.letters = letters;
  }
}
