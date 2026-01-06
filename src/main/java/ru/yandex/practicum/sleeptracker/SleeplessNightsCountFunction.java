package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SleeplessNightsCountFunction implements SleepAnalysisFunction {

    private static final LocalTime NIGHT_START = LocalTime.MIDNIGHT;
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);
    private static final LocalTime NOON = LocalTime.NOON;

    @Override
    public SleepAnalysisResult analyze(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult("Количество бессонных ночей", 0L);
        }

        List<SleepingSession> sorted = sessions.stream()
                .sorted(Comparator.comparing(SleepingSession::getStart))
                .toList();

        LocalDateTime firstStart = sorted.get(0).getStart();
        LocalDateTime lastEnd = sorted.get(sorted.size() - 1).getEnd();

        LocalDate firstNight = firstStart.toLocalDate();
        if (firstStart.toLocalTime().isAfter(NOON)) {
            firstNight = firstNight.plusDays(1);
        }

        if (LocalDateTime.of(firstNight, NIGHT_END).isBefore(firstStart)) {
            firstNight = firstNight.plusDays(1);
        }

        LocalDate lastNightExclusive = lastEnd.toLocalDate();

        long nights = Period.between(firstNight, lastNightExclusive).getDays();
        if (nights <= 0) {
            return new SleepAnalysisResult("Количество бессонных ночей", 0L);
        }

        long count = Stream.iterate(firstNight, d -> d.plusDays(1))
                .limit(nights)
                .filter(night -> isSleeplessNight(night, sorted))
                .count();

        return new SleepAnalysisResult("Количество бессонных ночей", count);
    }

    private boolean isSleeplessNight(LocalDate date, List<SleepingSession> sessions) {
        LocalDateTime nightStart = LocalDateTime.of(date, NIGHT_START);
        LocalDateTime nightEnd = LocalDateTime.of(date, NIGHT_END);

        return sessions.stream()
                .noneMatch(s -> isOverlapping(s, nightStart, nightEnd));
    }

    private boolean isOverlapping(SleepingSession s, LocalDateTime from, LocalDateTime to) {
        return s.getStart().isBefore(to) && s.getEnd().isAfter(from);
    }
}

