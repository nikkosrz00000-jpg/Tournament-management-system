package com.tournament.model;

/** A player who is part of the main roster. */
public class StarterPlayer extends Player {

    public StarterPlayer(String name, String nickname) {
        super(name, nickname);
    }

    @Override
    public String getRole() {
        return "STARTER";
    }

    @Override
    public String describe() {
        return getNickname() + " (" + getName() + ") - Starter";
    }
}
