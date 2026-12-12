package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Vote;
import com.mafia.model.role.Civilian;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VotingBotTest {

    private final Player anya = new Player("Аня", new Civilian());
    private final Player boris = new Player("Борис", new Civilian());
    private final Player vera = new Player("Вера", new Civilian());
    private final Player dima = new Player("Дима", new Civilian());

    @Test
    void modelsChooseDifferentCandidatesAfterSameVotes() {
        VotingBot retaliatory = new RetaliatoryBot(anya);
        VotingBot consensus = new ConsensusBot(anya);
        for (Vote vote : List.of(new Vote(dima, anya), new Vote(vera, boris), new Vote(dima, boris))) {
            retaliatory.observeVote(vote);
            consensus.observeVote(vote);
        }

        List<Player> candidates = List.of(vera, boris, dima);
        assertEquals(dima, retaliatory.chooseVote(candidates).getCandidate());
        assertEquals(boris, consensus.chooseVote(candidates).getCandidate());
    }

    @Test
    void consensusCountsEachOtherVoterOnce() {
        ConsensusBot bot = new ConsensusBot(anya);
        bot.observeVote(new Vote(anya, boris));
        bot.observeVote(new Vote(vera, boris));
        bot.observeVote(new Vote(vera, boris));

        assertEquals(1, bot.suspicionOf(boris));
    }

    @Test
    void retaliatoryBotRemembersRepeatedVotesAndSkipsEliminatedPlayers() {
        VotingBot bot = new RetaliatoryBot(anya);
        bot.observeVote(new Vote(boris, anya));
        bot.observeVote(new Vote(vera, anya));
        bot.observeVote(new Vote(vera, anya));
        List<Player> candidates = List.of(anya, boris, vera);

        assertEquals(vera, bot.chooseVote(candidates).getCandidate());
        vera.kill();
        assertEquals(boris, bot.chooseVote(candidates).getCandidate());
    }
}
