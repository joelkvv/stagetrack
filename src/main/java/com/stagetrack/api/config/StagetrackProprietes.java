package com.stagetrack.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Les réglages « stagetrack.* » de application.properties. */
@ConfigurationProperties("stagetrack")
public record StagetrackProprietes(String jwtSecret, Duration jwtDuree, String emailExpediteur) {
}
