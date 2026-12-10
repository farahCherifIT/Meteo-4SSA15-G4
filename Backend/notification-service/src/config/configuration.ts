/** Settings, overridable with environment variables. */
export const config = {
  appName: 'notification-service',
  // Address registered in Eureka (the container name under Docker)
  host: process.env.INSTANCE_HOST ?? '127.0.0.1',
  port: Number(process.env.PORT ?? 8089),
  mongoUri:
    process.env.MONGO_URI ?? 'mongodb://localhost:27017/notification_db',
  rabbitmq: {
    enabled: (process.env.RABBITMQ_ENABLED ?? 'true') !== 'false',
    url: process.env.RABBITMQ_URL ?? 'amqp://guest:guest@localhost:5672',
  },
  eureka: {
    enabled: (process.env.EUREKA_ENABLED ?? 'true') !== 'false',
    host: process.env.EUREKA_HOST ?? 'localhost',
    port: Number(process.env.EUREKA_PORT ?? 8761),
    user: process.env.EUREKA_USER ?? 'admin',
    password: process.env.EUREKA_PASSWORD ?? 'admin123',
  },
};

/** Queues declared by the Spring services (default exchange, durable). */
export const QUEUES = {
  userCreated: 'userCreatedQueue',
  riskDetected: 'riskDetectedQueue',
  airQualityDegraded: 'airQualityDegradedQueue',
  severeForecast: 'severeForecastQueue',
};
