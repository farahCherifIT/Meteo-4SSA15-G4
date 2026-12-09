import { Module } from '@nestjs/common';
import { EurekaModule } from '../eureka/eureka.module.js';
import { NotificationsModule } from '../notifications/notifications.module.js';
import { UsersModule } from '../users/users.module.js';
import { EventsConsumer } from './events-consumer.service.js';

@Module({
  imports: [EurekaModule, NotificationsModule, UsersModule],
  providers: [EventsConsumer],
  exports: [EventsConsumer],
})
export class EventsModule {}
