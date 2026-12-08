package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Vote;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Оценивает кандидата по числу разных игроков, голосовавших против него.
 */
public class ConsensusBot extends VotingBot {

    private final Map<Player, Set<Player>> votersByCandidate = new HashMap<>();

    public ConsensusBot(Player player) {
        super(player);
    }

    @Override
    public void observeVote(Vote vote) {
        if (vote.getVoter() != player) {
            votersByCandidate.computeIfAbsent(vote.getCandidate(), candidate -> new HashSet<>())
                    .add(vote.getVoter());
        }
    }

    @Override
    protected int suspicionOf(Player candidate) {
        return votersByCandidate.getOrDefault(candidate, Set.of()).size();
    }
}
