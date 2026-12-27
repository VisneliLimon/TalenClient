package com.talenclient.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting<T> {
    private final String id;
    private final String name;
    protected T value;

    protected Setting(String id, String name, T defaultValue) {
        this.id = id;
        this.name = name;
        this.value = defaultValue;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public abstract JsonElement toJson();
    public abstract void fromJson(JsonElement element);

    public static class BooleanSetting extends Setting<Boolean> {
        public BooleanSetting(String id, String name, boolean defaultValue) {
            super(id, name, defaultValue);
        }

        public void toggle() {
            this.value = !this.value;
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(value);
        }

        @Override
        public void fromJson(JsonElement element) {
            if (element != null && element.isJsonPrimitive()) {
                this.value = element.getAsBoolean();
            }
        }
    }

    public static class NumberSetting extends Setting<Double> {
        private final double min;
        private final double max;
        private final double step;

        public NumberSetting(String id, String name, double defaultValue, double min, double max, double step) {
            super(id, name, defaultValue);
            this.min = min;
            this.max = max;
            this.step = step;
        }

        public double getMin() {
            return min;
        }

        public double getMax() {
            return max;
        }

        public double getStep() {
            return step;
        }

        @Override
        public void setValue(Double value) {
            double clamped = Math.max(min, Math.min(max, value));
            if (step > 0) {
                clamped = Math.round(clamped / step) * step;
            }
            this.value = clamped;
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(value);
        }

        @Override
        public void fromJson(JsonElement element) {
            if (element != null && element.isJsonPrimitive()) {
                setValue(element.getAsDouble());
            }
        }
    }
}
