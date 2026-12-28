package edu.course.lab08;

public final class PartStatistics {
    private final double sum;
    private final double average;

    private PartStatistics(double sum, double average) {
        this.sum = sum;
        this.average = average;
    }

    public static PartStatistics calculate(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("part must not be empty");
        }
        double sum = 0;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("part contains invalid number: " + value);
            }
            sum += value;
        }
        return new PartStatistics(sum, sum / values.length);
    }

    public double getSum() { return sum; }
    public double getAverage() { return average; }
}
