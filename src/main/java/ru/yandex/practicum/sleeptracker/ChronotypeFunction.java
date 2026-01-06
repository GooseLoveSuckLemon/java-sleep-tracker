package ru.yandex.practicum.sleeptracker;

import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ChronotypeFunction implements SleepAnalysisFunction {

    private static final LocalTime NIGHT_INTERVAL_START = LocalTime.MIDNIGHT;
    private static final LocalTime NIGHT_INTERVAL_END = LocalTime.of(6, 0);

    @Override
    public SleepAnalysisResult analyze(List<SleepingSession> sessions) {
        Map<Chronotype, Long> counts = sessions.stream()
                .filter(this::isNightSession)
                .map(this::classifyNight)
                .collect(
                        () -> new EnumMap<>(Chronotype.class),
                        (map, type) -> map.merge(type, 1L, Long::sum),
                        (m1, m2) -> m2.forEach((k, v) -> m1.merge(k, v, Long::sum))
                );

        Chronotype userType = determineUserChronotype(counts);
        return new SleepAnalysisResult("Тип пользователя", userType);
    }

    private boolean isNightSession(SleepingSession session) {
        LocalTime startTime = session.getStart().toLocalTime();
        LocalTime endTime = session.getEnd().toLocalTime();


        return startTime.isBefore(NIGHT_INTERVAL_END) || endTime.isAfter(NIGHT_INTERVAL_START);
    }

    private Chronotype classifyNight(SleepingSession session) {
        LocalTime sleepTime = session.getStart().toLocalTime();
        LocalTime wakeTime = session.getEnd().toLocalTime();

        boolean isOwl = sleepTime.isAfter(LocalTime.of(23, 0)) &&
                wakeTime.isAfter(LocalTime.of(9, 0));

        boolean isLark = sleepTime.isBefore(LocalTime.of(22, 0)) &&
                wakeTime.isBefore(LocalTime.of(7, 0));

        if (isOwl) {
            return Chronotype.OWL;
        } else if (isLark) {
            return Chronotype.LARK;
        } else {
            return Chronotype.DOVE;
        }
    }

    private Chronotype determineUserChronotype(Map<Chronotype, Long> counts) {
        long owls = counts.getOrDefault(Chronotype.OWL, 0L);
        long larks = counts.getOrDefault(Chronotype.LARK, 0L);
        long doves = counts.getOrDefault(Chronotype.DOVE, 0L);

        if (owls > larks && owls > doves) {
            return Chronotype.OWL;
        }
        if (larks > owls && larks > doves) {
            return Chronotype.LARK;
        }

        return Chronotype.DOVE;
    }
}

