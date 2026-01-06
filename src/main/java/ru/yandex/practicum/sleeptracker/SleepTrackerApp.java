package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SleepTrackerApp {

    private final List<SleepAnalysisFunction> functions;

    public SleepTrackerApp(List<SleepAnalysisFunction> functions) {
        this.functions = functions;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Используется: java SleepTrackerApp <path-to-log-file>");
            return;
        }

        String path = args[0];
        List<SleepingSession> sessions = readSessions(path);

        SleepTrackerApp app = new SleepTrackerApp(List.of(
                new TotalSessionsFunction(), //
                new MinDurationFunction(), //
                new MaxDurationFunction(), //
                new AvgDurationFunction(), //
                new BadQualityCountFunction(), //
                new SleeplessNightsCountFunction(),
                new ChronotypeFunction()
        ));

        app.functions.stream()
                .map(f -> f.analyze(sessions))
                .forEach(result -> System.out.println(result.toString()));
    }

    private static List<SleepingSession> readSessions(String filePath) throws IOException {
        try (Stream<String> lines = Files.lines(Path.of(filePath))) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(SleepTrackerApp::parseSession)
                    .collect(Collectors.toList());
        }
    }

    private static SleepingSession parseSession(String line) {
        // формат: "dd.MM.yy HH:mm;dd.MM.yy HH:mm;QUALITY"
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Неверная строка: " + line);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

        LocalDateTime start = LocalDateTime.parse(parts[0].trim(), formatter);
        LocalDateTime end = LocalDateTime.parse(parts[1].trim(), formatter);
        SleepQuality quality = SleepQuality.valueOf(parts[2].trim());

        return new SleepingSession(start, end, quality);
    }
}
