package com.mavasbel.template.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mavasbel.template.adapters.secrets.EnvSecretsAdapter;
import com.mavasbel.template.controllers.cli.ApplicationResult;
import com.mavasbel.template.controllers.cli.GreetingCli;
import com.mavasbel.template.ports.outbound.ClockPort;
import com.mavasbel.template.ports.outbound.LocalePort;
import com.mavasbel.template.ports.outbound.PersistencePort;
import com.mavasbel.template.ports.outbound.SecretsPort;
import com.mavasbel.template.services.GreetService;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("component")
@Tag("UC-GRET")
class GreetingCliComponentTest {

    private final LocalePort locale = (tag, key) -> switch (key) {
        case "greeting" -> "{greeting}, {name}! ({date})";
        case "error.missing_config" -> "missing configuration: {name}";
        default -> "invalid configuration: {name}";
    };
    private final ClockPort clock = () -> LocalDate.of(2026, 12, 20);
    private final PersistencePort persistence = new com.mavasbel.template.testsupport.InMemoryPersistenceAdapter();

    private GreetingCli cli(Map<String, String> env, Set<String> allowed) {
        SecretsPort secrets = new EnvSecretsAdapter(env, allowed);
        return new GreetingCli(new GreetService(locale, secrets, clock, persistence), locale);
    }

    @Test
    void positiveGreeting() {
        GreetingCli cli = cli(Map.of("GREETING_WORD", "Hello"), Set.of("GREETING_WORD"));
        ApplicationResult result = cli.execute(new String[] {"en", "Ada"});
        assertEquals(new ApplicationResult(0, "Hello, Ada! (2026-12-20)"), result);
    }

    @Test
    void negativeCaseMissingSecret() {
        GreetingCli cli = cli(Map.of(), Set.of());
        ApplicationResult result = cli.execute(new String[] {"en", "Ada"});
        assertEquals(3, result.exitCode());
        assertEquals("error: missing configuration: GREETING_WORD", result.message());
    }

    @Test
    void negativeCaseInvalidName() {
        GreetingCli cli = cli(Map.of("GREETING_WORD", "Hello"), Set.of("GREETING_WORD"));
        ApplicationResult result = cli.execute(new String[] {"en", ""});
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: name", result.message());
    }

    @Test
    void negativeCaseWrongArgCount() {
        GreetingCli cli = cli(Map.of("GREETING_WORD", "Hello"), Set.of("GREETING_WORD"));
        ApplicationResult result = cli.execute(new String[] {"en"});
        assertEquals(2, result.exitCode());
        assertEquals("error: invalid configuration: ARGS", result.message());
    }
}
