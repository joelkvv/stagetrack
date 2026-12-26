package com.stagetrack.api.offre;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Les réglages « adzuna.* ». La clé reste sur le serveur : le navigateur ne la voit jamais. */
@ConfigurationProperties("adzuna")
public record AdzunaProprietes(String url, String appId, String appKey, int appelsParMinute) {

    boolean configure() {
        return appId != null && !appId.isBlank() && appKey != null && !appKey.isBlank();
    }
}
