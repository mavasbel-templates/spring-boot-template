package com.mavasbel.template.domain.errors;

public final class MissingError extends TemplateException {

    public MissingError(String key, String name) {
        super(key, name);
    }

    @Override
    public int exitCode() {
        return 3;
    }
}
