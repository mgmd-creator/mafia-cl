package com.mafia.service;

import com.mafia.model.Game;
import com.mafia.model.Player;
import com.mafia.model.Team;
import com.mafia.model.role.Civilian;
import com.mafia.model.role.Commissioner;
import com.mafia.model.role.Doctor;
import com.mafia.model.role.Lover;
import com.mafia.model.role.Mafia;
import com.mafia.model.role.Role;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Создаёт партию и проверяет условия победы.
 */
public class GameService {

    public Game createGame(List<String> names) {
        int mafiaCount = names == null ? 0 : Math.max(1, names.size() / 3);
        return createGame(names, mafiaCount);
    }

    public Game createGame(List<String> names, int mafiaCount) {
        if (names == null || names.size() < 5) {
            throw new IllegalArgumentException("Нужно минимум 5 игроков");
        }
        if (mafiaCount < 1 || mafiaCount > names.size() - 4 || mafiaCount >= names.size() - mafiaCount) {
            throw new IllegalArgumentException("Недопустимое число мафиози");
        }

        Set<String> uniqueNames = new HashSet<>();

        for (String name : names) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Имя игрока не может быть пустым");
            }
            if (!uniqueNames.add(name)) {
                throw new IllegalArgumentException("Имена игроков не должны повторяться");
            }
        }

        List<Role> roles = new ArrayList<>();

        for (int i = 0; i < mafiaCount; i++) {
            roles.add(new Mafia());
        }

        roles.add(new Commissioner());
        roles.add(new Doctor());
        roles.add(new Lover());

        while (roles.size() < names.size()) {
            roles.add(new Civilian());
        }

        Collections.shuffle(roles);

        List<Player> players = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            players.add(new Player(names.get(i), roles.get(i)));
        }

        initializeKnowledge(players);

        return new Game(players);
    }

    private void initializeKnowledge(List<Player> players) {
        for (Player player : players) {
            player.getKnowledge().rememberTeam(player, player.getRole().getTeam());
        }

        List<Player> mafia = new ArrayList<>();
        for (Player player : players) {
            if (player.isMafia()) {
                mafia.add(player);
            }
        }

        for (Player player : mafia) {
            for (Player teammate : mafia) {
                if (player != teammate) {
                    player.getKnowledge().rememberTeam(teammate, Team.MAFIA);
                }
            }
        }
    }

    public Optional<Team> checkWinner(Game game) {
        if (game.getAliveMafiaCount() == 0) {
            return Optional.of(Team.CIVILIANS);
        }

        if (game.getAliveMafiaCount() >= game.getAliveCityCount()) {
            return Optional.of(Team.MAFIA);
        }

        return Optional.empty();
    }
}
