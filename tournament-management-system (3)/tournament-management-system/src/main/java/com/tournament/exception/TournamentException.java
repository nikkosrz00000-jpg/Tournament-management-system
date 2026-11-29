package com.tournament.exception;

/**
 * Thrown when an operation is not allowed in the current tournament state
 * (for example: removing a team after the tournament started).
 */
public class TournamentException extends Exception {

    private static final long serialVersionUID = 1L;

    public TournamentException(String message) {
        super(message);
    }
}
