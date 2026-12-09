package com.mafia;

import com.mafia.bot.ConsensusBot;
import com.mafia.bot.RetaliatoryBot;
import com.mafia.bot.VotingBot;
import com.mafia.model.Game;
import com.mafia.model.Player;
import com.mafia.service.GameService;
import com.mafia.view.ConsoleView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("--tournament")) {
            new Tournament().run();
            return;
        }

        ConsoleView view = new ConsoleView();
        GameService gameService = new GameService();

        view.printHeader();

        int playerCount = view.readInt("Сколько игроков? (минимум 5): ");
        while (playerCount < 5) {
            playerCount = view.readInt("Минимум 5 игроков. Сколько игроков? ");
        }

        List<String> names = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();

        while (names.size() < playerCount) {
            String name = view.readLine("Имя игрока " + (names.size() + 1) + ": ");

            if (name == null || name.isBlank()) {
                view.print("Имя не может быть пустым.");
                continue;
            }
            if (!usedNames.add(name)) {
                view.print("Игрок с таким именем уже есть.");
                continue;
            }

            names.add(name);
        }

        Game game = gameService.createGame(names);
        Map<Player, VotingBot> bots = new HashMap<>();
        while (true) {
            String name = view.readLine("Кому включить бота? Имя или Enter для начала партии: ");
            if (name.isEmpty()) {
                break;
            }
            if (!usedNames.contains(name)) {
                view.print("Игрока с таким именем нет.");
                continue;
            }
            for (Player player : game.getPlayers()) {
                if (player.getName().equals(name)) {
                    int model = view.readInt("Модель бота (1 — злопамятный, 2 — по общим подозрениям): ");
                    while (model != 1 && model != 2) {
                        model = view.readInt("Выберите 1 или 2: ");
                    }
                    VotingBot bot = model == 1 ? new RetaliatoryBot(player) : new ConsensusBot(player);
                    bots.put(player, bot);
                    break;
                }
            }
        }

        new GameRunner().play(game, bots, view, Integer.MAX_VALUE);
    }
}
