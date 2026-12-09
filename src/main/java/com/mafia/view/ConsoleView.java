package com.mafia.view;

import com.mafia.model.Player;

import java.io.Console;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/**
 * Консольный ввод и вывод.
 */
public class ConsoleView {

    private final Scanner scanner;
    private final PrintWriter writer;

    public ConsoleView() {
        this(true);
    }

    public ConsoleView(boolean interactive) {
        Console console = interactive ? System.console() : null;
        if (console != null) {
            scanner = new Scanner(console.reader());
            writer = console.writer();
        } else {
            scanner = interactive ? new Scanner(System.in, StandardCharsets.UTF_8) : null;
            writer = new PrintWriter(System.out, true);
        }
    }

    public void printHeader() {
        print("=== ИГРА «МАФИЯ» ===");
    }

    public void print(String message) {
        if (scanner != null) {
            writer.println(message);
        }
    }

    public String readLine(String prompt) {
        if (scanner == null) {
            throw new IllegalStateException("В автоматической партии ввод отключён");
        }
        writer.print(prompt);
        writer.flush();
        return scanner.nextLine();
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);

            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                print("Введите число.");
            }
        }
    }

    public void pauseForDiscussion() {
        if (scanner != null) {
            readLine("Обсуждение. Нажмите Enter, чтобы перейти к голосованию...");
        }
    }

    public Player choosePlayer(String prompt, List<Player> candidates, Player actor) {
        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("Нет доступных игроков");
        }

        if (candidates.size() == 1) {
            return candidates.get(0);
        }

        while (true) {
            print("Доступные игроки:");
            for (int i = 0; i < candidates.size(); i++) {
                print((i + 1) + ". " + candidates.get(i).getName());
            }

            int choice = readInt(prompt);

            if (choice < 1 || choice > candidates.size()) {
                print("Неверный номер.");
                continue;
            }

            Player selected = candidates.get(choice - 1);

            if (actor != null && selected == actor) {
                print("Нельзя выбрать себя.");
                continue;
            }

            return selected;
        }
    }
}
