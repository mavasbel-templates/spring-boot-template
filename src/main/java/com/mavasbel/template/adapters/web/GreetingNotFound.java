package com.mavasbel.template.adapters.web;

public final class GreetingNotFound extends RuntimeException {
    public GreetingNotFound(long id) {
        super("greeting not found: " + id);
    }
}
