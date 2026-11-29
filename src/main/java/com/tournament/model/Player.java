package com.tournament.model;

/**
 * Abstract parent of all players. Subclasses decide how a player is
 * described and which role the player has.
 */
public abstract class Player {

    private String name;
    private String nickname;

    public Player(String name, String nickname) {
        this.name = InputRules.requireText(name, "Player name");
        this.nickname = InputRules.requireText(nickname, "Nickname");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputRules.requireText(name, "Player name");
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = InputRules.requireText(nickname, "Nickname");
    }

    /** Role used in the save file, e.g. STARTER or SUBSTITUTE. */
    public abstract String getRole();

    /** Text shown to the user. Each subclass formats it differently. */
    public abstract String describe();

    @Override
    public String toString() {
        return describe();
    }
}
