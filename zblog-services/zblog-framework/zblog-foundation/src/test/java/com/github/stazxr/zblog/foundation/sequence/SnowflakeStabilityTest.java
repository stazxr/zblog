package com.github.stazxr.zblog.foundation.sequence;

import com.github.stazxr.zblog.foundation.sequence.core.snowflake.SnowflakeSequenceGenerator;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** 验证受控时钟和并发调用下的序号唯一性。 */
class SnowflakeStabilityTest {
    private static class Clock extends SnowflakeSequenceGenerator {
        long now = System.currentTimeMillis();

        Clock() {
            super(0, 0);
        }

        @Override
        protected long timeMillsGen() {
            return now;
        }
    }

    @Test
    void smallRollbackUsesRemainingSequence() {
        Clock clock = new Clock();
        long first = Long.parseLong(clock.nextId());
        clock.now -= 5;
        assertEquals(first + 1, Long.parseLong(clock.nextId()));
        clock.now--;
        assertThrows(SequenceException.class, clock::nextId);
    }

    @Test
    void exhaustedClockNeverReusesSequence() {
        Clock clock = new Clock();
        for (int i = 0; i < 4096; i++) {
            clock.nextId();
        }
        assertThrows(SequenceException.class, clock::nextId);
        Thread.currentThread().interrupt();
        try {
            assertThrows(SequenceException.class, clock::nextId);
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
        clock.now++;
        assertEquals(0L, Long.parseLong(clock.nextId()) & 4095);
    }

    @Test
    void nodeBoundsAndConcurrentUniqueness() {
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeSequenceGenerator(8, 0));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeSequenceGenerator(0, 128));
        SnowflakeSequenceGenerator generator = new SnowflakeSequenceGenerator(7, 127);
        assertEquals(50000, IntStream.range(0, 50000).parallel().mapToObj(i -> generator.nextId()).distinct().count());
    }
}
