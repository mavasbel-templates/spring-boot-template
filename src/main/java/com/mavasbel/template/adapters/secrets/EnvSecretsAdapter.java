package com.mavasbel.template.adapters.secrets;

import com.mavasbel.template.domain.errors.MissingError;
import com.mavasbel.template.ports.outbound.SecretsPort;
import java.util.Map;
import java.util.Set;

public final class EnvSecretsAdapter implements SecretsPort {

    private final Map<String, String> environment;
    private final Set<String> allowedPaths;

    public EnvSecretsAdapter(Map<String, String> environment, Set<String> allowedPaths) {
        this.environment = Map.copyOf(environment);
        this.allowedPaths = Set.copyOf(allowedPaths);
    }

    @Override
    public String require(String name) {
        if (!allowedPaths.contains(name)) {
            throw new MissingError("error.missing_config", name);
        }
        String value = environment.get(name);
        if (value == null || value.isBlank()) {
            throw new MissingError("error.missing_config", name);
        }
        return value;
    }
}
