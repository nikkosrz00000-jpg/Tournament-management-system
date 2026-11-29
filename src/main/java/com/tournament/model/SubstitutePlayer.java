package com.tournament.model;

/** A reserve player who plays only when a starter is unavailable. */
public class SubstitutePlayer extends Player {

    public SubstitutePlayer(String name, String nickname) {
        super(name, nickname);
    }

    @Override
    public String getRole() {
        return "SUBSTITUTE";
    }

    @Override
    public String describe() {
        return getNickname() + " (" + getName() + ") - Substitute [reserve]";
    }
}
