package de.demo.guessword.dto;

import java.util.List;

public record GuessResponse(List<LetterState> letters, boolean isCorrect) {}
