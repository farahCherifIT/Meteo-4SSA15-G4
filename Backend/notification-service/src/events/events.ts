/** Payloads published by the other services (JSON). */

export interface UserCreatedEvent {
  userId: number;
  email: string;
  createdAt: string;
}

export interface RiskDetectedEvent {
  riskId: number;
  ruleId: number;
  cityId: number;
  riskType: string;
  level: string;
  message: string;
  detectedAt: string;
}

/** The publisher (air-quality-service) is not connected yet: fields are read leniently. */
export interface AirQualityDegradedEvent {
  cityId: number;
  level?: string;
  aqi?: number;
  message?: string;
  measuredAt?: string;
}

/** Published by forecast-service when a forecast announces dangerous weather. */
export interface SevereForecastEvent {
  forecastId: number;
  cityId: number;
  forecastDate: string;
  condition: string;
  level: string;
  message: string;
}
