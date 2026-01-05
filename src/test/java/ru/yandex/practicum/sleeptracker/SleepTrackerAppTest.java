package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SleepTrackerAppTest {

    private SleepSession session(String start, String end, SleepQuality q) {
        return new SleepSession(
                java.time.LocalDateTime.parse(start),
                java.time.LocalDateTime.parse(end),
                q
        );
    }

    // 1. TEST: TotalSessionsFunction

    @Test
    void totalSessions_zero() {
        TotalSessionsFunction f = new TotalSessionsFunction();
        AnalysResult r = f.analysisFunction(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void totalSessions_three() {
        TotalSessionsFunction f = new TotalSessionsFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T07:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T08:00", SleepQuality.NORMAL),
                session("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.BAD)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(3L, r.getValue());
    }


    // 2. TEST: MinTimeSleep

    @Test
    void minDuration_empty() {
        MinTimeSleep f = new MinTimeSleep();
        AnalysResult r = f.analysisFunction(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void minDuration_correct() {
        MinTimeSleep f = new MinTimeSleep();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD), // 480
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL) // 60
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(60L, r.getValue());
    }


    // 3. TEST: MaxTimeSleep

    @Test
    void maxDuration_empty() {
        MaxTimeSleep f = new MaxTimeSleep();
        AnalysResult r = f.analysisFunction(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void maxDuration_correct() {
        MaxTimeSleep f = new MaxTimeSleep();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD), // 480
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL) // 60
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(480L, r.getValue());
    }


    // 4. TEST: AvgTimeSleep

    @Test
    void avgDuration_empty() {
        AvgTimeSleep f = new AvgTimeSleep();
        AnalysResult r = f.analysisFunction(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void avgDuration_correct() {
        AvgTimeSleep f = new AvgTimeSleep();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD), // 480
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL) // 60
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(270L, r.getValue()); // (480 + 60) / 2
    }


    // 5. TEST: BadCountSession
    @Test
    void badQuality_none() {
        BadCountSession f = new BadCountSession();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.NORMAL)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(0L, r.getValue());
    }

    @Test
    void badQuality_some() {
        BadCountSession f = new BadCountSession();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.BAD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.BAD),
                session("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.GOOD)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(2L, r.getValue());
    }


    // 6. TEST: NightCountFunction
    @Test
    void sleepless_empty() {
        NightCountFunction f = new NightCountFunction();
        AnalysResult r = f.analysisFunction(List.of());
        assertEquals(0L, r.getValue());
    }

    @Test
    void sleepless_none() {
        NightCountFunction f = new NightCountFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-02T07:00", SleepQuality.GOOD),
                session("2025-10-02T23:30", "2025-10-03T06:30", SleepQuality.NORMAL)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(0L, r.getValue());
    }

    @Test
    void sleepless_one() {
        NightCountFunction f = new NightCountFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T07:00", "2025-10-01T11:00", SleepQuality.GOOD), // дневной
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.GOOD)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(1L, r.getValue());
    }

    @Test
    void sleepless_crossMonth() {
        NightCountFunction f = new NightCountFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-31T23:00", "2025-11-01T07:00", SleepQuality.GOOD)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(0L, r.getValue());
    }


    // 7. TEST: ClassesFunction
    @Test
    void chronotype_allOwls() {
        ClassesFunction f = new ClassesFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD),
                session("2025-10-02T23:45", "2025-10-03T09:30", SleepQuality.NORMAL)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(Classes.OWL, r.getValue());
    }

    @Test
    void chronotype_allLarks() {
        ClassesFunction f = new ClassesFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T21:00", "2025-10-02T06:00", SleepQuality.GOOD),
                session("2025-10-02T20:30", "2025-10-03T05:30", SleepQuality.NORMAL)
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(Classes.LARK, r.getValue());
    }

    @Test
    void chronotype_dovesDominate() {
        ClassesFunction f = new ClassesFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T22:30", "2025-10-02T08:00", SleepQuality.GOOD), // голубь
                session("2025-10-02T23:30", "2025-10-03T08:00", SleepQuality.NORMAL), // голубь
                session("2025-10-03T21:00", "2025-10-04T06:00", SleepQuality.NORMAL) // жаворонок
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(Classes.DOVE, r.getValue());
    }

    @Test
    void chronotype_tieReturnsDove() {
        ClassesFunction f = new ClassesFunction();
        List<SleepSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD), // сова
                session("2025-10-02T21:00", "2025-10-03T06:00", SleepQuality.NORMAL) // жаворонок
        );
        AnalysResult r = f.analysisFunction(sessions);
        assertEquals(Classes.DOVE, r.getValue());
    }
}
