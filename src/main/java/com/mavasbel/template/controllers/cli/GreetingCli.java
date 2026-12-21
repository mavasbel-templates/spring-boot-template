package com.mavasbel.template.controllers.cli;

import com.mavasbel.template.domain.errors.BadInputError;
import com.mavasbel.template.domain.errors.TemplateException;
import com.mavasbel.template.ports.inbound.GreetUseCase;
import com.mavasbel.template.ports.outbound.LocalePort;

public final class GreetingCli {

    private final GreetUseCase useCase;
    private final LocalePort locale;

    public GreetingCli(GreetUseCase useCase, LocalePort locale) {
        this.useCase = useCase;
        this.locale = locale;
    }

    public ApplicationResult execute(String[] args) {
        if (args.length != 2) {
            return failure(new BadInputError("error.config_invalid", "ARGS"), "en");
        }
        try {
            return new ApplicationResult(0, useCase.greet(args[0], args[1]));
        } catch (TemplateException e) {
            return failure(e, args[0]);
        }
    }

    private ApplicationResult failure(TemplateException e, String localeTag) {
        String template;
        try {
            template = locale.text(localeTag, e.key());
        } catch (BadInputError invalidLocale) {
            template = locale.text("en", e.key());
        }
        return new ApplicationResult(e.exitCode(), "error: " + template.replace("{name}", e.name()));
    }
}
