package com.empik.fixtures;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

@Configuration
public class ClockMock {
    @Bean
    @Primary
    public Clock testClock() {
        Instant fixedInstant = Instant.parse("2025-09-15T10:00:00Z");
        return Clock.fixed(fixedInstant, ZoneOffset.UTC);
    }
}
