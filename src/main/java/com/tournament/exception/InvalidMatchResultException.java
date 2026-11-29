package com.tournament.exception;

/**
 * Thrown when a match result is not valid
 * (for example: the winner's score is not higher than the loser's score).
 */
public class InvalidMatchResultException extends TournamentException {

    private static final long serialVersionUID = 1L;

    public InvalidMatchResultException(String message) {
        super(message);
    }
}
