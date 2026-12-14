package de.demo.guessword.exceptions;

public class InvalidGuessException extends RuntimeException {
  public InvalidGuessException(String message) {
    super(message);
  }
}
