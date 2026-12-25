package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    private final DataSample s1 = new DataSample("S-3", "cat", "camera-1", 128, SampleStatus.READY);
    private final DataSample s2 = new DataSample("S-1", "dog", "camera-2", 64, SampleStatus.RAW);
    private final DataSample s3 = new DataSample("S-2", "fox", "camera-1", 64, SampleStatus.READY);
    private final DataSample s4 = new DataSample("S-4", "owl", "microphone", 16, SampleStatus.LABELED);

    private List<DataSample> samples() {
        List<DataSample> list = new ArrayList<>();
        list.add(s1);
        list.add(s2);
        list.add(s3);
        list.add(s4);
        return list;
    }

    @Test
    void countsByStatus() {
        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(samples());

        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.RAW));
        assertEquals(1, counts.get(SampleStatus.LABELED));
    }

    @Test
    void uniqueSourcesWithoutDuplicates() {
        Set<String> sources = SampleAnalytics.uniqueSources(samples());

        assertEquals(List.of("camera-1", "camera-2", "microphone"), new ArrayList<>(sources));
    }

    @Test
    void sortsByFeatureCountThenById() {
        List<DataSample> sorted = SampleAnalytics.sortedByFeatureCountAndId(samples());

        assertEquals(List.of(s4, s2, s3, s1), sorted);
    }

    @Test
    void sortingDoesNotChangeOriginalList() {
        List<DataSample> original = samples();

        SampleAnalytics.sortedByFeatureCountAndId(original);

        assertEquals(List.of(s1, s2, s3, s4), original);
    }

    @Test
    void emptyListGivesEmptyResults() {
        List<DataSample> empty = new ArrayList<>();

        assertTrue(SampleAnalytics.countByStatus(empty).isEmpty());
        assertTrue(SampleAnalytics.uniqueSources(empty).isEmpty());
        assertTrue(SampleAnalytics.sortedByFeatureCountAndId(empty).isEmpty());
    }
}
