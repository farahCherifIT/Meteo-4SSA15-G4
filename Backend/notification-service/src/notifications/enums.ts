export enum NotificationChannel {
  EMAIL = 'EMAIL',
  SMS = 'SMS',
  PUSH = 'PUSH',
}

export enum NotificationStatus {
  PENDING = 'PENDING',
  SENT = 'SENT',
  FAILED = 'FAILED',
}

export enum NotificationType {
  USER_CREATED = 'USER_CREATED',
  RISK_DETECTED = 'RISK_DETECTED',
  AIR_QUALITY_DEGRADED = 'AIR_QUALITY_DEGRADED',
  SEVERE_FORECAST = 'SEVERE_FORECAST',
}
