package com.mafia;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TournamentTest {

    @Test
    void tournamentReportsCorrectTotalsAndPercentages() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream console = System.out;
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            Main.main(new String[]{"--tournament"});
        } finally {
            System.setOut(console);
        }

        List<String> rows = output.toString(StandardCharsets.UTF_8).lines()
                .filter(line -> line.startsWith("Партий: "))
                .toList();
        assertEquals(4, rows.size());

        int[] games = {334, 333, 333, 1000};
        int[] totals = new int[3];
        Pattern outcome = Pattern.compile("(\\d+) \\((\\d+,\\d)%\\)");
        for (int row = 0; row < rows.size(); row++) {
            assertTrue(rows.get(row).startsWith("Партий: " + games[row] + " |"));
            Matcher matcher = outcome.matcher(rows.get(row));
            int sum = 0;
            for (int i = 0; i < totals.length; i++) {
                assertTrue(matcher.find(), rows.get(row));
                int count = Integer.parseInt(matcher.group(1));
                double percent = Double.parseDouble(matcher.group(2).replace(',', '.'));
                assertEquals(100.0 * count / games[row], percent, 0.05);
                sum += count;
                if (row < 3) {
                    totals[i] += count;
                } else {
                    assertEquals(totals[i], count);
                }
            }
            assertEquals(games[row], sum);
        }
    }
}
