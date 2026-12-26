package com.stagetrack.api.offre;

import java.util.Locale;

/** Une recherche normalisée : « Java » et « java  » donnent la même, donc un seul appel à Adzuna. */
record Recherche(String quoi, String ou, boolean stage, int page) {

    Recherche {
        quoi = normaliser(quoi);
        ou = normaliser(ou);
    }

    String motsCles() {
        return stage && !quoi.contains("stage") ? (quoi + " stage").strip() : quoi;
    }

    private static String normaliser(String texte) {
        return texte == null ? "" : texte.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
