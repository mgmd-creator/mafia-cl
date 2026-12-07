package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Vote;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RetaliatoryBot {

    private final Player player;
    private final Map<Player, Integer> suspicions = new HashMap<>();

    public RetaliatoryBot(Player player) {
        this.player = Objects.requireNonNull(player);
    }

    public void observeVote(Vote vote) {
        if (vote.getCandidate() == player) {
            Player voter = vote.getVoter();
            suspicions.put(voter, suspicions.getOrDefault(voter, 0) + 1);
        }
    }

    public Vote chooseVote(List<Player> candidates) {
        Player chosen = null;
        int highestSuspicion = -1;

        for (Player candidate : candidates) {
            if (candidate == player || !candidate.isAlive()) {
                continue;
            }
            int suspicion = suspicions.getOrDefault(candidate, 0);
            if (suspicion > highestSuspicion) {
                chosen = candidate;
                highestSuspicion = suspicion;
            }
        }

        if (chosen == null) {
            throw new IllegalArgumentException("Нет доступных кандидатов для голосования");
        }
        return new Vote(player, chosen);
    }
}
