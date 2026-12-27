package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    private DataAnalytics() {
    }

    public static List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public static List<String> sortedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(sample -> sample.getLabel().strip().toLowerCase())
                .distinct()
                .sorted()
                .toList();
    }

    public static Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource, Collectors.counting()));
    }

    public static Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::getFeatureCount));
    }

    public static List<DataSample> sortedBySourceThenFeatureCount(List<DataSample> samples) {
        return samples.stream()
                .sorted(Comparator.comparing(DataSample::getSource)
                        .thenComparingInt(DataSample::getFeatureCount))
                .toList();
    }
}
