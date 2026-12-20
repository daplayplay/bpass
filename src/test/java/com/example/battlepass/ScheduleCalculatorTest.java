package com.example.battlepass;

import com.example.battlepass.model.ScheduleStatus;
import com.example.battlepass.service.ScheduleCalculator;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduleCalculatorTest {

    @Test
    void evaluatesBeforeAfterAndDuring31DaySeason() {
        OffsetDateTime start = OffsetDateTime.parse("2026-12-01T00:00:00+00:00");
        Instant startInstant = start.toInstant();

        assertEquals(ScheduleStatus.State.NOT_STARTED,
                ScheduleCalculator.evaluate(start, startInstant.minusSeconds(1)).state());

        ScheduleStatus day1 = ScheduleCalculator.evaluate(start, startInstant);
        assertEquals(ScheduleStatus.State.ACTIVE, day1.state());
        assertEquals(1, day1.currentDay());

        ScheduleStatus day31 = ScheduleCalculator.evaluate(start, startInstant.plus(Duration.ofDays(30)));
        assertEquals(ScheduleStatus.State.ACTIVE, day31.state());
        assertEquals(31, day31.currentDay());

        ScheduleStatus ended = ScheduleCalculator.evaluate(start, startInstant.plus(Duration.ofDays(31)));
        assertEquals(ScheduleStatus.State.ENDED, ended.state());
    }
}
