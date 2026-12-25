package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    public static final Comparator<DataSample> BY_FEATURE_COUNT_THEN_ID = new Comparator<DataSample>() {
        @Override
        public int compare(DataSample a, DataSample b) {
            int result = Integer.compare(a.getFeatureCount(), b.getFeatureCount());
            if (result != 0) {
                return result;
            }
            return a.getId().compareTo(b.getId());
        }
    };

    private SampleAnalytics() {
    }

    public static Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            Integer current = counts.get(sample.getStatus());
            counts.put(sample.getStatus(), current == null ? 1 : current + 1);
        }
        return counts;
    }

    public static Set<String> uniqueSources(List<DataSample> samples) {
        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public static List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        List<DataSample> copy = new ArrayList<>(samples);
        copy.sort(BY_FEATURE_COUNT_THEN_ID);
        return copy;
    }
}
