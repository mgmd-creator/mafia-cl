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
import java.util.Map;

/**
 * Проводит 1000 автоматических партий с разными составами ролей.
 */
public class Tournament {

    private static final List<String> NAMES = List.of(
            "Игрок 1", "Игрок 2", "Игрок 3", "Игрок 4", "Игрок 5", "Игрок 6", "Игрок 7");
    private static final int MAX_DAYS = 100;

    private final GameService gameService = new GameService();
    private final GameRunner runner = new GameRunner();
    private final ConsoleView view = new ConsoleView(false);

    public void run() {
        System.out.println("Турнир: 1000 партий, по 7 игроков.");
        playGroup(1, 334);
        playGroup(2, 333);
        playGroup(3, 333);
    }

    private void playGroup(int mafiaCount, int games) {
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
        int unfinished = games - cityWins - mafiaWins;
        System.out.printf("Мафия: %d, мирные: %d, комиссар: 1, доктор: 1, любовница: 1%n",
                mafiaCount, NAMES.size() - mafiaCount - 3);
        System.out.printf("Партий: %d | Победы города: %d | Победы мафии: %d | Без победителя: %d%n",
                games, cityWins, mafiaWins, unfinished);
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
}
