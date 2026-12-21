package com.mavasbel.template.adapters.time;

import com.mavasbel.template.ports.outbound.ClockPort;
import java.time.Clock;
import java.time.LocalDate;

public final class SystemClockAdapter implements ClockPort {

    @Override
    public LocalDate today() {
        return LocalDate.now(Clock.systemUTC());
    }
}
