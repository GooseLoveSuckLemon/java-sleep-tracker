package ru.yandex.practicum.sleeptracker;

import java.util.List;

public class AvgDurationFunction implements SleepAnalysisFunction {

    @Override
    public SleepAnalysisResult analyze(List<SleepingSession> sessions) {
        double avg = sessions.stream()
                .mapToLong(SleepingSession::getDurationMinutes)
                .average()
                .orElse(0.0);

        long rounded = Math.round(avg);

        return new SleepAnalysisResult("Средняя продолжительность сессии (мин)", rounded);
    }
}
