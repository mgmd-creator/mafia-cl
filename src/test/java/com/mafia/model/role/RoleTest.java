package com.mafia.model.role;

import com.mafia.model.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void allRolesReturnExpectedActionType() {
        Player actor = new Player("Актор", new Civilian());
        Player target = new Player("Цель", new Mafia());

        assertEquals(NightActionType.NONE, new Civilian().perform(actor, target).getType());
        assertEquals(NightActionType.KILL, new Mafia().perform(actor, target).getType());
        assertEquals(NightActionType.HEAL, new Doctor().perform(actor, target).getType());
        assertEquals(NightActionType.BLOCK, new Lover().perform(actor, target).getType());
        assertEquals(NightActionType.CHECK, new Commissioner().perform(actor, target).getType());

        assertFalse(new Civilian().hasNightAction());
        assertFalse(new Mafia().hasNightAction());
        assertTrue(new Commissioner().hasNightAction());
        assertTrue(new Doctor().hasNightAction());
        assertTrue(new Lover().hasNightAction());

        assertTrue(new Doctor().canTargetSelf());
        assertFalse(new Commissioner().canTargetSelf());
    }
}
