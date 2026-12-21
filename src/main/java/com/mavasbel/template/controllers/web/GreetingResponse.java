package com.mavasbel.template.controllers.web;

import com.mavasbel.template.domain.models.GreetingRecord;

public record GreetingResponse(long id, String locale, String name, String greeting) {
    public static GreetingResponse from(GreetingRecord record) {
        return new GreetingResponse(record.id(), record.locale(), record.name(), record.greeting());
    }
}
