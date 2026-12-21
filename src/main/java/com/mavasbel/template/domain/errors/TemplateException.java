package com.mavasbel.template.domain.errors;

public abstract sealed class TemplateException extends RuntimeException permits MissingError, BadInputError {

    private final String key;
    private final String name;

    protected TemplateException(String key, String name) {
        super(key + ":" + name);
        this.key = key;
        this.name = name;
    }

    public String key() {
        return key;
    }

    public String name() {
        return name;
    }

    public abstract int exitCode();
}
