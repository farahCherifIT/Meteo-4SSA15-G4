import { Controller, Get, Res } from '@nestjs/common';
import { InjectConnection } from '@nestjs/mongoose';
import { ApiExcludeController } from '@nestjs/swagger';
import type { Response } from 'express';
import type { Connection } from 'mongoose';
import { config } from './config/configuration.js';
import { AppService } from './app.service.js';
import { EventsConsumer } from './events/events-consumer.service.js';

/** /health and /info, like the Spring Actuator endpoints. */
@ApiExcludeController()
@Controller()
export class AppController {
  constructor(
    private readonly appService: AppService,
    @InjectConnection() private readonly mongo: Connection,
    private readonly events: EventsConsumer,
  ) {}

  @Get('health')
  health(@Res({ passthrough: true }) res: Response) {
    const mongoUp = this.mongo.readyState === 1;
    const rabbitUp = !config.rabbitmq.enabled || this.events.isConnected();
    const status = mongoUp && rabbitUp ? 'UP' : 'DOWN';
    res.status(status === 'UP' ? 200 : 503);
    return {
      status,
      components: {
        mongo: { status: mongoUp ? 'UP' : 'DOWN' },
        rabbitmq: {
          status: rabbitUp ? 'UP' : 'DOWN',
          details: { enabled: config.rabbitmq.enabled },
        },
      },
    };
  }

  @Get('info')
  info() {
    return this.appService.getInfo();
  }
}
