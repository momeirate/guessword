package de.demo.guessword.persistence;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "word")
public class Word {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;

  private String letters;
  private LocalDate usedOn;

  protected Word() {}

  public Word(long id, String letters, LocalDate used_on) {
    this.id = id;
    this.letters = letters;
    this.usedOn = used_on;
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

  public LocalDate getUsedOn() {
    return usedOn;
  }

  public void setUsedOn(LocalDate usedOn) {
    this.usedOn = usedOn;
  }
}
