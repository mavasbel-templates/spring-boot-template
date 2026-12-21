package com.mavasbel.template.ports.outbound;

import java.time.LocalDate;

public interface ClockPort {
    LocalDate today();
}
