package com.tournament.strategy;

import com.tournament.model.Team;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Orders the teams randomly. */
public class RandomSeedingStrategy implements SeedingStrategy {

    @Override
    public List<Team> seed(List<Team> teams) {
        List<Team> seeded = new ArrayList<>(teams);
        Collections.shuffle(seeded);
        return seeded;
    }

    @Override
    public String getName() {
        return "Random";
    }
}
