package com.mavasbel.template.services;

import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.ports.inbound.GreetUseCase;
import com.mavasbel.template.ports.outbound.ClockPort;
import com.mavasbel.template.ports.outbound.LocalePort;
import com.mavasbel.template.ports.outbound.PersistencePort;
import com.mavasbel.template.ports.outbound.SecretsPort;

public final class GreetService implements GreetUseCase {

    private final LocalePort locale;
    private final SecretsPort secrets;
    private final ClockPort clock;
    private final PersistencePort persistence;

    public GreetService(LocalePort locale, SecretsPort secrets, ClockPort clock, PersistencePort persistence) {
        this.locale = locale;
        this.secrets = secrets;
        this.clock = clock;
        this.persistence = persistence;
    }

    @Override
    public String greet(String localeTag, String name) {
        return greetAndSave(localeTag, name).greeting();
    }

    @Override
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
