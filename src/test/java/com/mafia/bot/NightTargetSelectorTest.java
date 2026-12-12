package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Team;
import com.mafia.model.role.Civilian;
import com.mafia.model.role.Commissioner;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NightTargetSelectorTest {

    @Test
    void commissionerPrefersAnUncheckedLivingPlayer() {
        Player commissioner = new Player("Аня", new Commissioner());
        Player known = new Player("Борис", new Civilian());
        Player unknown = new Player("Вера", new Civilian());
        Player dead = new Player("Дима", new Civilian());
        dead.kill();
        commissioner.getKnowledge().rememberTeam(known, Team.CIVILIANS);

        NightTargetSelector selector = new NightTargetSelector(new Random(1));
        List<Player> candidates = List.of(commissioner, known, dead, unknown);
        assertEquals(unknown, selector.chooseTarget(commissioner, candidates));
    }
}
