package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SleepTrackerAppTest {

    private SleepingSession s(String start, String end, SleepQuality q) {
        return new SleepingSession(
                java.time.LocalDateTime.parse(start),
                java.time.LocalDateTime.parse(end),
                q
        );
    }


    @Test
    void totalSessions_zero() {
        TotalSessionsFunction f = new TotalSessionsFunction();
        SleepAnalysisResult r = f.analyze(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void totalSessions_three() {
        TotalSessionsFunction f = new TotalSessionsFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:00", "2025-10-02T07:00", SleepQuality.GOOD),
                s("2025-10-02T23:00", "2025-10-03T08:00", SleepQuality.NORMAL),
                s("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.BAD)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(3L, r.getValue());
    }


    @Test
    void minDuration_empty() {
        MinDurationFunction f = new MinDurationFunction();
        SleepAnalysisResult r = f.analyze(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void minDuration_correct() {
        MinDurationFunction f = new MinDurationFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                s("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(60L, r.getValue());
    }

    @Test
    void maxDuration_empty() {
        MaxDurationFunction f = new MaxDurationFunction();
        SleepAnalysisResult r = f.analyze(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void maxDuration_correct() {
        MaxDurationFunction f = new MaxDurationFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                s("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(480L, r.getValue());
    }

    @Test
    void avgDuration_empty() {
        AvgDurationFunction f = new AvgDurationFunction();
        SleepAnalysisResult r = f.analyze(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void avgDuration_correct() {
        AvgDurationFunction f = new AvgDurationFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                s("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(270L, r.getValue());
    }

    @Test
    void badQuality_none() {
        BadQualityCountFunction f = new BadQualityCountFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                s("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(0L, r.getValue());
    }

    @Test
    void badQuality_some() {
        BadQualityCountFunction f = new BadQualityCountFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.BAD),
                s("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.BAD),
                s("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.GOOD)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(2L, r.getValue());
    }

    @Test
    void sleepless_empty() {
        SleeplessNightsCountFunction f = new SleeplessNightsCountFunction();
        SleepAnalysisResult r = f.analyze(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void sleepless_none() {
        SleeplessNightsCountFunction f = new SleeplessNightsCountFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T23:00", "2025-10-02T07:00", SleepQuality.GOOD),
                s("2025-10-02T23:30", "2025-10-03T06:30", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(0L, r.getValue());
    }

    @Test
    void sleepless_one() {
        SleeplessNightsCountFunction f = new SleeplessNightsCountFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T07:00", "2025-10-01T11:00", SleepQuality.GOOD),
                s("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.GOOD)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(1L, r.getValue());
    }

    @Test
    void sleepless_crossMonth() {
        SleeplessNightsCountFunction f = new SleeplessNightsCountFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-31T23:00", "2025-11-01T07:00", SleepQuality.GOOD)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(0L, r.getValue());
    }


    @Test
    void chronotype_allOwls() {
        ChronotypeFunction f = new ChronotypeFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD),
                s("2025-10-02T23:45", "2025-10-03T09:30", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(Chronotype.OWL, r.getValue());
    }

    @Test
    void chronotype_allLarks() {
        ChronotypeFunction f = new ChronotypeFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T21:00", "2025-10-02T06:00", SleepQuality.GOOD),
                s("2025-10-02T20:30", "2025-10-03T05:30", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(Chronotype.LARK, r.getValue());
    }

    @Test
    void chronotype_dovesDominate() {
        ChronotypeFunction f = new ChronotypeFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T22:30", "2025-10-02T08:00", SleepQuality.GOOD),
                s("2025-10-02T23:30", "2025-10-03T08:00", SleepQuality.NORMAL),
                s("2025-10-03T21:00", "2025-10-04T06:00", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(Chronotype.DOVE, r.getValue());
    }

    @Test
    void chronotype_tieReturnsDove() {
        ChronotypeFunction f = new ChronotypeFunction();
        List<SleepingSession> sessions = List.of(
                s("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD),
                s("2025-10-02T21:00", "2025-10-03T06:00", SleepQuality.NORMAL)
        );
        SleepAnalysisResult r = f.analyze(sessions);
        assertEquals(Chronotype.DOVE, r.getValue());
    }
}
