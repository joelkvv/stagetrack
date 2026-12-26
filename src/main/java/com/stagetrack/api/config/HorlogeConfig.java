package com.stagetrack.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** L'heure de Paris partout, même si le serveur est ailleurs. Les tests peuvent fixer la date. */
@Configuration
public class HorlogeConfig {

    public static final String FUSEAU = "Europe/Paris";

    @Bean
    Clock horloge() {
        return Clock.system(ZoneId.of(FUSEAU));
    }
}
