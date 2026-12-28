package edu.course.lab08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartStatisticsTest {

    @Test
    void calculatesSumAndAverage() {
        PartStatistics stats = PartStatistics.calculate(new double[]{1, 2, 3, 4});

        assertEquals(10.0, stats.getSum(), 1e-9);
        assertEquals(2.5, stats.getAverage(), 1e-9);
    }

    @Test
    void emptyPartIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PartStatistics.calculate(new double[0]));
    }

    @Test
    void invalidNumberIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> PartStatistics.calculate(new double[]{1, Double.NaN}));
    }
}
