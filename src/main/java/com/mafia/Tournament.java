package com.mafia;

import com.mafia.bot.ConsensusBot;
import com.mafia.bot.RetaliatoryBot;
import com.mafia.bot.VotingBot;
import com.mafia.model.Game;
import com.mafia.model.Player;
import com.mafia.model.Team;
import com.mafia.service.GameService;
import com.mafia.view.ConsoleView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Проводит 1000 автоматических партий с разными составами ролей.
 */
public class Tournament {

    private static final List<String> NAMES = List.of(
            "Игрок 1", "Игрок 2", "Игрок 3", "Игрок 4", "Игрок 5", "Игрок 6", "Игрок 7");
    private static final int MAX_DAYS = 100;
    private static final int TOTAL_GAMES = 1000;
    private static final int GROUP_COUNT = 3;
    private static final Locale OUTPUT_LOCALE = Locale.forLanguageTag("ru-RU");

    private final GameService gameService = new GameService();
    private final GameRunner runner = new GameRunner();
    private final ConsoleView view = new ConsoleView(false);

    public void run() {
        System.out.printf("Турнир: %d партий, по %d игроков.%n", TOTAL_GAMES, NAMES.size());
        Results total = new Results(0, 0, 0);
        for (int mafiaCount = 1; mafiaCount <= GROUP_COUNT; mafiaCount++) {
            int games = TOTAL_GAMES / GROUP_COUNT;
            if (mafiaCount <= TOTAL_GAMES % GROUP_COUNT) {
                games++;
            }
            Results group = playGroup(mafiaCount, games);
            total = total.plus(group);

            System.out.printf("Мафия: %d, мирные: %d, комиссар: 1, доктор: 1, любовница: 1%n",
                    mafiaCount, NAMES.size() - mafiaCount - 3);
            printResults(group);
        }
        System.out.println("\nОбщий итог турнира");
        printResults(total);
    }

    private Results playGroup(int mafiaCount, int games) {
        int cityWins = 0;
        int mafiaWins = 0;
        for (int i = 0; i < games; i++) {
            Game game = gameService.createGame(NAMES, mafiaCount);
            runner.play(game, createBots(game.getPlayers()), view, MAX_DAYS);

            if (game.getWinner() == Team.CIVILIANS) {
                cityWins++;
            } else if (game.getWinner() == Team.MAFIA) {
                mafiaWins++;
            }
        }
        return new Results(games, cityWins, mafiaWins);
    }

    private void printResults(Results results) {
        int unfinished = results.games() - results.cityWins() - results.mafiaWins();
        System.out.printf(OUTPUT_LOCALE,
                "Партий: %d | Победы города: %d (%.1f%%) | Победы мафии: %d (%.1f%%) | Без победителя: %d (%.1f%%)%n",
                results.games(),
                results.cityWins(), 100.0 * results.cityWins() / results.games(),
                results.mafiaWins(), 100.0 * results.mafiaWins() / results.games(),
                unfinished, 100.0 * unfinished / results.games());
    }

    private Map<Player, VotingBot> createBots(List<Player> players) {
        List<Player> shuffled = new ArrayList<>(players);
        Collections.shuffle(shuffled);
        Map<Player, VotingBot> bots = new HashMap<>();
        for (int i = 0; i < shuffled.size(); i++) {
            Player player = shuffled.get(i);
            bots.put(player, i % 2 == 0 ? new RetaliatoryBot(player) : new ConsensusBot(player));
        }
        return bots;
    }

    private record Results(int games, int cityWins, int mafiaWins) {
        Results plus(Results other) {
            return new Results(games + other.games, cityWins + other.cityWins, mafiaWins + other.mafiaWins);
        }
    }
}
