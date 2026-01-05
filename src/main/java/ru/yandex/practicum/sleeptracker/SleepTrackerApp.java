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

    private final List<AnalysisFunction> functions;

    public SleepTrackerApp(List<AnalysisFunction> functions) {
        this.functions = functions;
    }

    private static List<SleepSession> readSessions(String filePatch) throws IOException {
        try (Stream<String> lines = Files.lines(Path.of(filePatch))) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(SleepTrackerApp::parse)
                    .collect(Collectors.toList());
        }
    }

    private static SleepSession parse(String line) {
        //dd.MM.yy HH:mm; dd.MM.yy HH:mm; QUALITY
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Ошибка в строке " + line);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

        LocalDateTime start = LocalDateTime.parse(parts[0].trim(), formatter);
        LocalDateTime end = LocalDateTime.parse(parts[1].trim(), formatter);
        SleepQuality quality = SleepQuality.valueOf(parts[2].trim());

        return new SleepSession(start, end, quality);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Используется заданный LOG файл");
            return;
        }

        String patch = args[0];
        List<SleepSession> sessions = readSessions(patch);

        SleepTrackerApp app = new SleepTrackerApp(List.of(
                new TotalSessionsFunction(),
                new MinTimeSleep(),
                new MinTimeSleep(),
                new AvgTimeSleep(),
                new BadCountSession(),
                new NightCountFunction(),
                new ClassesFunction()
        ));

        app.functions.stream()
                .map(f -> f.analysisFunction(sessions))
                .forEach(result -> System.out.println(result.toString()));

    }
}