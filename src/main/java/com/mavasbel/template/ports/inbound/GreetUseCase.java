package com.mavasbel.template.ports.inbound;

import com.mavasbel.template.domain.models.GreetingRecord;

public interface GreetUseCase {
    String greet(String localeTag, String name);

    GreetingRecord greetAndSave(String localeTag, String name);
}
