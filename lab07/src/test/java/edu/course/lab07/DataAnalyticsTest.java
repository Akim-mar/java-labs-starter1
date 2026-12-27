package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataSample cat = new DataSample("S-1", " Cat ", "camera-1", 128, SampleStatus.READY);
    private final DataSample dog = new DataSample("S-2", "dog", "camera-2", 64, SampleStatus.RAW);
    private final DataSample fox = new DataSample("S-3", "fox", "camera-1", 32, SampleStatus.READY);
    private final DataSample cat2 = new DataSample("S-4", "cat", "microphone", 16, SampleStatus.LABELED);

    private List<DataSample> samples() {
        return new ArrayList<>(List.of(cat, dog, fox, cat2));
    }

    @Test
    void filterByStatusReturnsMatching() {
        assertEquals(List.of(cat, fox), DataAnalytics.filterByStatus(samples(), SampleStatus.READY));
        assertEquals(List.of(dog), DataAnalytics.filterByStatus(samples(), SampleStatus.RAW));
    }

    @Test
    void filterByStatusCanBeEmpty() {
        List<DataSample> onlyReady = List.of(cat, fox);

        assertTrue(DataAnalytics.filterByStatus(onlyReady, SampleStatus.RAW).isEmpty());
    }

    @Test
    void labelsAreNormalizedUniqueAndSorted() {
        assertEquals(List.of("cat", "dog", "fox"), DataAnalytics.sortedLabels(samples()));
    }

    @Test
    void countsBySource() {
        Map<String, Long> counts = DataAnalytics.countBySource(samples());

        assertEquals(Map.of("camera-1", 2L, "camera-2", 1L, "microphone", 1L), counts);
    }

    @Test
    void maxByFeatureCountFound() {
        assertEquals(Optional.of(cat), DataAnalytics.maxByFeatureCount(samples()));
    }

    @Test
    void maxByFeatureCountOnEmptyListIsEmpty() {
        assertTrue(DataAnalytics.maxByFeatureCount(new ArrayList<>()).isEmpty());
    }

    @Test
    void sortsBySourceThenFeatureCount() {
        assertEquals(List.of(fox, cat, dog, cat2), DataAnalytics.sortedBySourceThenFeatureCount(samples()));
    }

    @Test
    void emptyListGivesEmptyResults() {
        List<DataSample> empty = new ArrayList<>();

        assertTrue(DataAnalytics.filterByStatus(empty, SampleStatus.READY).isEmpty());
        assertTrue(DataAnalytics.sortedLabels(empty).isEmpty());
        assertTrue(DataAnalytics.countBySource(empty).isEmpty());
        assertTrue(DataAnalytics.sortedBySourceThenFeatureCount(empty).isEmpty());
    }

    @Test
    void oneElement() {
        List<DataSample> one = List.of(dog);

        assertEquals(List.of("dog"), DataAnalytics.sortedLabels(one));
        assertEquals(Map.of("camera-2", 1L), DataAnalytics.countBySource(one));
        assertEquals(Optional.of(dog), DataAnalytics.maxByFeatureCount(one));
        assertEquals(List.of(dog), DataAnalytics.sortedBySourceThenFeatureCount(one));
    }

    @Test
    void inputListIsNotChanged() {
        List<DataSample> input = samples();
        List<DataSample> copy = new ArrayList<>(input);

        DataAnalytics.filterByStatus(input, SampleStatus.READY);
        DataAnalytics.sortedLabels(input);
        DataAnalytics.countBySource(input);
        DataAnalytics.maxByFeatureCount(input);
        DataAnalytics.sortedBySourceThenFeatureCount(input);

        assertEquals(copy, input);
    }
}
