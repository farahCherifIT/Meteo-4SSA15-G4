package com.meteo.airquality.entity;

/** Niveau de qualite de l'air deduit de l'indice AQI. */
public enum AirQualityLevel {
    BON, MOYEN, MAUVAIS_SENSIBLES, MAUVAIS, TRES_MAUVAIS, DANGEREUX;

    public static AirQualityLevel fromAqi(int aqi) {
        if (aqi <= 50) return BON;
        if (aqi <= 100) return MOYEN;
        if (aqi <= 150) return MAUVAIS_SENSIBLES;
        if (aqi <= 200) return MAUVAIS;
        if (aqi <= 300) return TRES_MAUVAIS;
        return DANGEREUX;
    }
}
