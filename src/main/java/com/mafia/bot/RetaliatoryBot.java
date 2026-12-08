package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Vote;

import java.util.HashMap;
import java.util.Map;

public class RetaliatoryBot extends VotingBot {

    private final Map<Player, Integer> suspicions = new HashMap<>();

    public RetaliatoryBot(Player player) {
        super(player);
    }

    @Override
    public void observeVote(Vote vote) {
        if (vote.getCandidate() == player) {
            Player voter = vote.getVoter();
            suspicions.put(voter, suspicions.getOrDefault(voter, 0) + 1);
        }
    }

    @Override
    protected int suspicionOf(Player candidate) {
        return suspicions.getOrDefault(candidate, 0);
    }
}
