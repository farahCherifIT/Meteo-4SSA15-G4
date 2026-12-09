import { Test, TestingModule } from '@nestjs/testing';
import { getConnectionToken } from '@nestjs/mongoose';
import { AppController } from './app.controller.js';
import { AppService } from './app.service.js';
import { EventsConsumer } from './events/events-consumer.service.js';

async function build(mongoState: number, rabbitUp: boolean) {
  const app: TestingModule = await Test.createTestingModule({
    controllers: [AppController],
    providers: [
      AppService,
      { provide: getConnectionToken(), useValue: { readyState: mongoState } },
      { provide: EventsConsumer, useValue: { isConnected: () => rabbitUp } },
    ],
  }).compile();
  return app.get<AppController>(AppController);
}

describe('AppController', () => {
  it('/info returns the application name', async () => {
    const controller = await build(1, true);
    expect(controller.info().app.name).toBe('notification-service');
  });

  it('/health is UP when MongoDB and RabbitMQ are up', async () => {
    const controller = await build(1, true);
    const res = { status: vi.fn() };
    const body = controller.health(res as never);
    expect(body.status).toBe('UP');
    expect(res.status).toHaveBeenCalledWith(200);
  });

  it('/health is DOWN (503) when MongoDB is down', async () => {
    const controller = await build(0, true);
    const res = { status: vi.fn() };
    const body = controller.health(res as never);
    expect(body.status).toBe('DOWN');
    expect(res.status).toHaveBeenCalledWith(503);
  });
});
