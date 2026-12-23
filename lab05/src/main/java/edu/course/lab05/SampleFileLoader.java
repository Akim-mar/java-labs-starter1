package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {
    public static final String HEADER = "id;label;source;featureCount;status";
    private static final String[] FIELDS = {"id", "label", "source", "featureCount", "status"};

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        if (lines.isEmpty() || !lines.get(0).strip().equals(HEADER)) {
            throw new DataLoadingException("Invalid header in " + path, null);
        }

        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            DataSample sample = parseLine(line, i + 1, errors);
            if (sample != null) {
                samples.add(sample);
            }
        }
        return new LoadResult(samples, errors);
    }

    private DataSample parseLine(String line, int lineNumber, List<ValidationError> errors) {
        String[] parts = line.split(";", -1);
        if (parts.length != FIELDS.length) {
            errors.add(new ValidationError(lineNumber, "line",
                    "expected " + FIELDS.length + " fields but was " + parts.length));
            return null;
        }

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].strip();
            if (parts[i].isEmpty()) {
                errors.add(new ValidationError(lineNumber, FIELDS[i], "must not be empty"));
                return null;
            }
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(parts[3]);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "featureCount", "not a number: " + parts[3]));
            return null;
        }
        if (featureCount <= 0) {
            errors.add(new ValidationError(lineNumber, "featureCount", "must be positive"));
            return null;
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(parts[4]);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status", "unknown status: " + parts[4]));
            return null;
        }

        return new DataSample(parts[0], parts[1], parts[2], featureCount, status);
    }
}
