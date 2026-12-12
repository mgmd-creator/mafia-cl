package com.mafia.model;

import com.mafia.model.role.Civilian;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void gameStartsAtNightAndExcludesDeadPlayers() {
        Player alive = new Player("Аня", new Civilian());
        Player dead = new Player("Борис", new Civilian());
        Game game = new Game(List.of(alive, dead));

        assertEquals(GamePhase.NIGHT, game.getPhase());
        assertTrue(dead.isAlive());

        dead.kill();

        assertFalse(dead.isAlive());
        assertEquals(List.of(alive), game.getAlivePlayers());
        assertEquals(1, game.getAliveCityCount());
    }
}
