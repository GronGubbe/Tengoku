package net.grongubbe.tengoku.client.options;

import java.util.List;
import java.util.Objects;

public final class Option<T> {
    private final String name;
    private final T defaultValue;
    private final Range range;
    private final List<T> allowedValues;
    private T value;

    public Option(String name, T defaultValue) {
        this(name, defaultValue, null, List.of());
    }

    public Option(String name, T defaultValue, Range range) {
        this(name, defaultValue, range, List.of());
    }

    public Option(String name, T defaultValue, List<T> allowedValues) {
        Objects.requireNonNull(allowedValues, "allowedValues");

        if (allowedValues.isEmpty()) {
            throw new IllegalArgumentException("Allowed values must not be empty");
        }

        this(name, defaultValue, null, allowedValues);
    }

    private Option(String name, T defaultValue, Range range, List<T> allowedValues) {
        this.name = Objects.requireNonNull(name, "name");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.range = range;
        this.allowedValues = List.copyOf(allowedValues);

        if (range != null && !this.allowedValues.isEmpty()) {
            throw new IllegalArgumentException("An option cannot have both a range and fixed values");
        }

        if (range != null && (!(defaultValue instanceof Number number) || !range.contains(number.doubleValue()))) {
            throw new IllegalArgumentException("Default value of " + defaultValue + " is outside the range for option '" + name + "'");
        }

        if (!this.allowedValues.isEmpty() && !this.allowedValues.contains(defaultValue)) {
            throw new IllegalArgumentException("Default value of " + defaultValue + " is not allowed for option '" + name + "'");
        }

        this.value = defaultValue;
    }

    public record Range(double minimum, double maximum) {
        public Range {
            if (!Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum > maximum) {
                throw new IllegalArgumentException("Range bounds must be finite and minimum must not exceed maximum");
            }
        }

        private boolean contains(double value) {
            return Double.isFinite(value) && value >= minimum && value <= maximum;
        }
    }

    public String getName() {
        return name;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        Objects.requireNonNull(value, "value");

        if (range != null && (!(value instanceof Number number) || !range.contains(number.doubleValue()))) {
            throw new IllegalArgumentException("Value of " + value + " is outside the range for option '" + name + "'");
        }

        if (!allowedValues.isEmpty() && !allowedValues.contains(value)) {
            throw new IllegalArgumentException("Value of " + value + " is not allowed for option '" + name + "'");
        }

        this.value = value;
    }
}