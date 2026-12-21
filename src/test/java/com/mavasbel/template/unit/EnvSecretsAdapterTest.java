package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mavasbel.template.adapters.secrets.EnvSecretsAdapter;
import com.mavasbel.template.domain.errors.MissingError;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-GRET")
class EnvSecretsAdapterTest {

    @Test
    void returnsAllowedPresentValue() {
        EnvSecretsAdapter adapter = new EnvSecretsAdapter(Map.of("GREETING_WORD", "Hello"), Set.of("GREETING_WORD"));
        assertEquals("Hello", adapter.require("GREETING_WORD"));
    }

    @Test
    void negativeCaseDeniedWhenNotInAllowList() {
        EnvSecretsAdapter adapter = new EnvSecretsAdapter(Map.of("GREETING_WORD", "Hello"), Set.of());
        MissingError error = assertThrows(MissingError.class, () -> adapter.require("GREETING_WORD"));
        assertEquals("error.missing_config", error.key());
        assertEquals(3, error.exitCode());
    }

    @Test
    void negativeCaseAllowedButMissingValue() {
        EnvSecretsAdapter adapter = new EnvSecretsAdapter(Map.of(), Set.of("GREETING_WORD"));
        assertThrows(MissingError.class, () -> adapter.require("GREETING_WORD"));
    }

    @Test
    void negativeCaseAllowedButBlankValue() {
        EnvSecretsAdapter adapter = new EnvSecretsAdapter(Map.of("GREETING_WORD", "  "), Set.of("GREETING_WORD"));
        assertThrows(MissingError.class, () -> adapter.require("GREETING_WORD"));
    }
}
