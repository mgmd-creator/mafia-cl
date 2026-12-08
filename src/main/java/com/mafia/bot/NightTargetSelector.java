package com.mafia.bot;

import com.mafia.model.Player;
import com.mafia.model.Team;
import com.mafia.model.role.Commissioner;
import com.mafia.model.role.Lover;

import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Выбирает цель ночного действия из доступных игроков.
 */
public class NightTargetSelector {

    private final RandomGenerator random;

    public NightTargetSelector(RandomGenerator random) {
        this.random = random;
    }

    public Player chooseTarget(Player actor, List<Player> candidates) {
        List<Player> eligible = candidates.stream()
                .filter(Player::isAlive)
                .filter(candidate -> candidate != actor || actor.getRole().canTargetSelf())
                .toList();
        if (eligible.isEmpty()) {
            throw new IllegalArgumentException("Нет доступных целей для ночного действия");
        }

        List<Player> preferred = eligible;
        if (actor.getRole() instanceof Commissioner) {
            preferred = eligible.stream()
                    .filter(candidate -> !actor.getKnowledge().knowsTeamOf(candidate))
                    .toList();
        } else if (actor.getRole() instanceof Lover) {
            preferred = eligible.stream()
                    .filter(candidate -> actor.getKnowledge().getKnownTeam(candidate).orElse(null) == Team.MAFIA)
                    .toList();
        }
        List<Player> targets = preferred.isEmpty() ? eligible : preferred;
        return targets.get(random.nextInt(targets.size()));
    }
}
