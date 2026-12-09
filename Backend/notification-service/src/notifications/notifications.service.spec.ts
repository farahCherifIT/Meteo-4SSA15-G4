import { Test } from '@nestjs/testing';
import { getModelToken } from '@nestjs/mongoose';
import {
  NotificationChannel,
  NotificationStatus,
  NotificationType,
} from './enums.js';
import { NotificationsService } from './notifications.service.js';
import { Counter } from './schemas/counter.schema.js';
import { Notification } from './schemas/notification.schema.js';

describe('NotificationsService', () => {
  it('creates a notification with the next id and marks it SENT', async () => {
    const create = vi.fn(async (data: Record<string, unknown>) => ({
      ...data,
      retryCount: 0,
      save: vi.fn(async function (this: unknown) {
        return this;
      }),
    }));
    const counterModel = {
      findOneAndUpdate: vi.fn(() => ({ exec: async () => ({ seq: 7 }) })),
    };
    const moduleRef = await Test.createTestingModule({
      providers: [
        NotificationsService,
        { provide: getModelToken(Notification.name), useValue: { create } },
        { provide: getModelToken(Counter.name), useValue: counterModel },
      ],
    }).compile();

    const service = moduleRef.get(NotificationsService);
    const result = await service.create({
      userId: 3,
      riskId: 12,
      type: NotificationType.RISK_DETECTED,
      channel: NotificationChannel.PUSH,
      message: 'hello',
    });

    expect(create).toHaveBeenCalledWith(
      expect.objectContaining({ _id: 7, userId: 3, riskId: 12 }),
    );
    expect(result.status).toBe(NotificationStatus.SENT);
    expect(result.sentAt).toBeInstanceOf(Date);
  });
});
