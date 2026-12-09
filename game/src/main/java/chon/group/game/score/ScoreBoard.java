package chon.group.game.score;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stores each completed run with the player's name and score. */
public final class ScoreBoard {
    private final Path recordsFile = Paths.get(System.getProperty("user.home"),
            ".moon-patrol", "records.tsv");
    private int highScore;
    private String highScoreName = "---";
    private final List<ScoreEntry> records = new ArrayList<>();

    public static final class ScoreEntry {
        private final String name;
        private final int points;

        private ScoreEntry(String name, int points) {
            this.name = name;
            this.points = points;
        }

        public String getName() { return name; }
        public int getPoints() { return points; }
    }

    public ScoreBoard() {
        if (!Files.exists(recordsFile)) return;
        try {
            for (String line : Files.readAllLines(recordsFile, StandardCharsets.UTF_8)) {
                String[] fields = line.split("\t", 2);
                if (fields.length != 2) continue;
                try {
                    int points = Integer.parseInt(fields[0]);
                    if (points < 0 || fields[1].trim().isEmpty()) continue;
                    records.add(new ScoreEntry(fields[1], points));
                    if (points > highScore) {
                        highScore = points;
                        highScoreName = fields[1];
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore a damaged entry and keep reading the others.
                }
            }
        } catch (IOException ignored) {
            // A damaged or unavailable record file must not prevent the game from opening.
        }
    }

    public void saveVictory(String name, int points) throws IOException {
        String cleanName = name.trim().replace('\t', ' ').replace('\n', ' ')
                .replace('\r', ' ');
        if (cleanName.isEmpty()) throw new IllegalArgumentException("Player name is required");
        Files.createDirectories(recordsFile.getParent());
        Files.write(recordsFile, (points + "\t" + cleanName + System.lineSeparator())
                        .getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        records.add(new ScoreEntry(cleanName, points));
        if (points > highScore) {
            highScore = points;
            highScoreName = cleanName;
        }
    }

    public int getHighScore() {
        return highScore;
    }

    public String getHighScoreName() {
        return highScoreName;
    }

    public List<ScoreEntry> getTopRecords(int limit) {
        List<ScoreEntry> top = new ArrayList<>(records);
        top.sort(Comparator.comparingInt(ScoreEntry::getPoints).reversed());
        return top.subList(0, Math.min(Math.max(limit, 0), top.size()));
    }

    public Path getRecordsFile() {
        return recordsFile;
    }
}
