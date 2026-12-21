package com.mavasbel.template.composition;

import java.util.Map;

public record EnvironmentValues(Map<String, String> values) {

    public EnvironmentValues {
        values = Map.copyOf(values);
    }

    @Override
    public Map<String, String> values() {
        return Map.copyOf(values);
    }
}
