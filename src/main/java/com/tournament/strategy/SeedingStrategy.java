package com.tournament.strategy;

import com.tournament.model.Team;
import java.util.List;

/** Strategy interface: different ways to order teams before the tournament starts. */
public interface SeedingStrategy {

    /** Returns a NEW list with the teams in seeding order (the input list is not changed). */
    List<Team> seed(List<Team> teams);

    String getName();
}
