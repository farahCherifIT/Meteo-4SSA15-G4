import { Injectable, Logger, OnModuleDestroy, OnModuleInit } from '@nestjs/common';
import * as amqp from 'amqplib';
import { config, QUEUES } from '../config/configuration.js';
import { EurekaService } from '../eureka/eureka.service.js';
import {
  NotificationChannel,
  NotificationType,
} from '../notifications/enums.js';
import { NotificationsService } from '../notifications/notifications.service.js';
import { UsersClient } from '../users/users-client.service.js';
import {
  AirQualityDegradedEvent,
  RiskDetectedEvent,
  SevereForecastEvent,
  UserCreatedEvent,
} from './events.js';

/** Consumes the four events addressed to notification-service (RabbitMQ). */
@Injectable()
export class EventsConsumer implements OnModuleInit, OnModuleDestroy {
  private readonly logger = new Logger(EventsConsumer.name);
  private connection?: amqp.ChannelModel;
  private connected = false;
  private stopped = false;
  private retryTimer?: NodeJS.Timeout;

  constructor(
    private readonly notifications: NotificationsService,
    private readonly users: UsersClient,
    private readonly eureka: EurekaService,
  ) {}

  onModuleInit(): void {
    if (!config.rabbitmq.enabled) {
      this.logger.warn('RabbitMQ disabled (RABBITMQ_ENABLED=false)');
      return;
    }
    // consume only once Eureka is ready, otherwise user-service cannot be found yet
    void this.eureka.ready().then(() => this.connect());
  }

  async onModuleDestroy(): Promise<void> {
    this.stopped = true;
    clearTimeout(this.retryTimer);
    await this.connection?.close().catch(() => undefined);
  }

  isConnected(): boolean {
    return this.connected;
  }

  private async connect(): Promise<void> {
    try {
      const connection = await amqp.connect(config.rabbitmq.url);
      const channel = await connection.createChannel();
      await channel.prefetch(10);
      // Same declaration as the Spring services: durable, default exchange
      for (const queue of Object.values(QUEUES)) {
        await channel.assertQueue(queue, { durable: true });
      }
      await this.listen(channel, QUEUES.userCreated, (e: UserCreatedEvent) =>
        this.onUserCreated(e),
      );
      await this.listen(channel, QUEUES.riskDetected, (e: RiskDetectedEvent) =>
        this.onRiskDetected(e),
      );
      await this.listen(
        channel,
        QUEUES.airQualityDegraded,
        (e: AirQualityDegradedEvent) => this.onAirQualityDegraded(e),
      );
      await this.listen(channel, QUEUES.severeForecast, (e: SevereForecastEvent) =>
        this.onSevereForecast(e),
      );

      this.connection = connection;
      this.connected = true;
      this.logger.log('Connected to RabbitMQ, listening on 4 queues');
      const onDown = () => {
        if (this.connected) {
          this.connected = false;
          this.logger.warn('RabbitMQ connection lost');
          this.scheduleReconnect();
        }
      };
      connection.on('close', onDown);
      connection.on('error', () => undefined);
    } catch (error) {
      this.logger.warn(`RabbitMQ unavailable (${String(error)}), retrying in 5 s`);
      this.scheduleReconnect();
    }
  }

  private scheduleReconnect(): void {
    if (this.stopped) return;
    this.retryTimer = setTimeout(() => void this.connect(), 5000);
  }

  private async listen<T>(
    channel: amqp.Channel,
    queue: string,
    handler: (event: T) => Promise<void>,
  ): Promise<void> {
    await channel.consume(queue, (message) => {
      if (!message) return;
      void (async () => {
        let event: T;
        try {
          event = JSON.parse(message.content.toString()) as T;
        } catch {
          this.logger.error(`Invalid JSON on ${queue}, message dropped`);
          channel.nack(message, false, false);
          return;
        }
        try {
          this.logger.log(`Event received on ${queue}: ${JSON.stringify(event)}`);
          await handler(event);
          channel.ack(message);
        } catch (error) {
          // one retry (requeue), then the message is dropped
          const requeue = !message.fields.redelivered;
          this.logger.error(
            `Processing failed on ${queue} (${requeue ? 'requeued' : 'dropped'}): ${String(error)}`,
          );
          channel.nack(message, false, requeue);
        }
      })();
    });
  }

  private async onUserCreated(event: UserCreatedEvent): Promise<void> {
    await this.notifications.create({
      userId: event.userId,
      type: NotificationType.USER_CREATED,
      channel: NotificationChannel.EMAIL,
      message: `Welcome! Your account (${event.email}) has been created.`,
    });
  }

  private async onRiskDetected(event: RiskDetectedEvent): Promise<void> {
    const recipients = await this.users.findSubscribersByCity(event.cityId);
    for (const user of recipients) {
      await this.notifications.create({
        userId: user.id,
        riskId: event.riskId,
        type: NotificationType.RISK_DETECTED,
        channel: NotificationChannel.PUSH,
        message: `[${event.level}] ${event.riskType}: ${event.message}`,
      });
    }
  }

  private async onAirQualityDegraded(event: AirQualityDegradedEvent): Promise<void> {
    if (event.cityId === undefined || event.cityId === null) {
      this.logger.warn('AirQualityDegradedEvent without cityId, ignored');
      return;
    }
    const recipients = await this.users.findSubscribersByCity(event.cityId);
    const details =
      event.message ??
      `air quality degraded${event.level ? ` (${event.level})` : ''}${
        event.aqi !== undefined ? `, AQI ${event.aqi}` : ''
      }`;
    for (const user of recipients) {
      await this.notifications.create({
        userId: user.id,
        type: NotificationType.AIR_QUALITY_DEGRADED,
        channel: NotificationChannel.PUSH,
        message: `Air quality alert for city ${event.cityId}: ${details}`,
      });
    }
  }

  /** forecast-service announced dangerous weather: warn the city's subscribers in advance. */
  private async onSevereForecast(event: SevereForecastEvent): Promise<void> {
    const recipients = await this.users.findSubscribersByCity(event.cityId);
    for (const user of recipients) {
      await this.notifications.create({
        userId: user.id,
        type: NotificationType.SEVERE_FORECAST,
        channel: NotificationChannel.PUSH,
        message: `[${event.level}] ${event.condition}: ${event.message}`,
      });
    }
  }
}
