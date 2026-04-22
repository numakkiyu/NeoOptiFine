package com.neooptifine.fabric.ui;

import java.util.List;

final class ClassicSliderAdapters {
    private ClassicSliderAdapters() {
    }

    static ClassicSliderAdapter<Integer> rangedIntegers(int min, int max) {
        return rangedIntegers(min, max, 1);
    }

    static ClassicSliderAdapter<Integer> rangedIntegers(int min, int max, int step) {
        if (max < min) {
            throw new IllegalArgumentException("max must be >= min");
        }
        if (step <= 0) {
            throw new IllegalArgumentException("step must be > 0");
        }

        return new ClassicSliderAdapter<>() {
            @Override
            public double toSliderValue(Integer value) {
                int clamped = clampToStep(value, min, max, step);
                return (double) (clamped - min) / (double) (max - min);
            }

            @Override
            public Integer fromSliderValue(double sliderValue) {
                int span = max - min;
                int raw = min + (int) Math.round(clamp(sliderValue) * span);
                return clampToStep(raw, min, max, step);
            }
        };
    }

    static ClassicSliderAdapter<Double> rangedDoubles(double min, double max, double step) {
        if (max < min) {
            throw new IllegalArgumentException("max must be >= min");
        }
        if (step <= 0.0D) {
            throw new IllegalArgumentException("step must be > 0");
        }

        return new ClassicSliderAdapter<>() {
            @Override
            public double toSliderValue(Double value) {
                double clamped = clampToStep(value, min, max, step);
                return (clamped - min) / (max - min);
            }

            @Override
            public Double fromSliderValue(double sliderValue) {
                double raw = min + (clamp(sliderValue) * (max - min));
                return clampToStep(raw, min, max, step);
            }
        };
    }

    static ClassicSliderAdapter<Integer> discreteIntegers(List<Integer> values) {
        return discrete(values);
    }

    static <T> ClassicSliderAdapter<T> discreteValues(List<T> values) {
        return discrete(values);
    }

    static ClassicSliderAdapter<Double> discreteDoubles(List<Double> values) {
        return discrete(values);
    }

    private static <T> ClassicSliderAdapter<T> discrete(List<T> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("values must not be empty");
        }

        return new ClassicSliderAdapter<>() {
            @Override
            public double toSliderValue(T value) {
                int lastIndex = values.size() - 1;
                for (int index = 0; index < values.size(); index++) {
                    if (values.get(index).equals(value)) {
                        return lastIndex == 0 ? 0.0D : (double) index / (double) lastIndex;
                    }
                }

                return 0.0D;
            }

            @Override
            public T fromSliderValue(double sliderValue) {
                int lastIndex = values.size() - 1;
                if (lastIndex == 0) {
                    return values.get(0);
                }

                int index = (int) Math.round(clamp(sliderValue) * lastIndex);
                return values.get(index);
            }
        };
    }

    private static double clamp(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }

    private static int clampToStep(int value, int min, int max, int step) {
        int clamped = Math.max(min, Math.min(max, value));
        int steps = Math.round((float) (clamped - min) / (float) step);
        int normalized = min + (steps * step);
        return Math.max(min, Math.min(max, normalized));
    }

    private static double clampToStep(double value, double min, double max, double step) {
        double clamped = Math.max(min, Math.min(max, value));
        double steps = Math.round((clamped - min) / step);
        double normalized = min + (steps * step);
        return Math.max(min, Math.min(max, normalized));
    }
}
