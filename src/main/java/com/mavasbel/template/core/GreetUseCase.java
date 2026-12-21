package com.mavasbel.template.core;

import com.mavasbel.template.core.errors.BadInputError;
import com.mavasbel.template.ports.ClockPort;
import com.mavasbel.template.ports.GreetingRecord;
import com.mavasbel.template.ports.LocalePort;
import com.mavasbel.template.ports.PersistencePort;
import com.mavasbel.template.ports.SecretsPort;

public final class GreetUseCase {

    private final LocalePort locale;
    private final SecretsPort secrets;
    private final ClockPort clock;
    private final PersistencePort persistence;

    public GreetUseCase(LocalePort locale, SecretsPort secrets, ClockPort clock, PersistencePort persistence) {
        this.locale = locale;
        this.secrets = secrets;
        this.clock = clock;
        this.persistence = persistence;
    }

    public String greet(String localeTag, String name) {
        return greetAndSave(localeTag, name).greeting();
    }

    public GreetingRecord greetAndSave(String localeTag, String name) {
        if (name == null || name.isBlank()) {
            throw new BadInputError("error.config_invalid", "name");
        }
        String word = secrets.require("GREETING_WORD");
        String template = locale.text(localeTag, "greeting");
        String date = clock.today().toString();
        String greeting =
                template.replace("{greeting}", word).replace("{name}", name).replace("{date}", date);
        long id = persistence.save(localeTag, name, greeting);
        return persistence.findById(id).orElseThrow(() -> new IllegalStateException("missing saved greeting: " + id));
    }
}
