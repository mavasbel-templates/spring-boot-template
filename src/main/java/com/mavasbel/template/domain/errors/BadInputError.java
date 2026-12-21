package com.mavasbel.template.domain.errors;

public final class BadInputError extends TemplateException {

    public BadInputError(String key, String name) {
        super(key, name);
    }

    @Override
    public int exitCode() {
        return 2;
    }
}
