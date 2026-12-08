package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Vote;

import java.util.List;
import java.util.Objects;

/**
 * Бот с собственной оценкой подозрений по завершённым голосованиям.
 */
public abstract class VotingBot {

    protected final Player player;

    protected VotingBot(Player player) {
        this.player = Objects.requireNonNull(player);
    }

    public abstract void observeVote(Vote vote);

    protected abstract int suspicionOf(Player candidate);

    public Vote chooseVote(List<Player> candidates) {
        Player chosen = null;
        int highestSuspicion = -1;

        for (Player candidate : candidates) {
            if (candidate == player || !candidate.isAlive()) {
                continue;
            }
            int suspicion = suspicionOf(candidate);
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
