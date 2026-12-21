package com.mavasbel.template.adapters;

import com.mavasbel.template.ports.ClockPort;
import java.time.Clock;
import java.time.LocalDate;

public final class SystemClockAdapter implements ClockPort {

    @Override
    public LocalDate today() {
        return LocalDate.now(Clock.systemUTC());
    }
}
