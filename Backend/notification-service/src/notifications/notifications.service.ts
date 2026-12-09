import { Injectable, Logger, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import {
  NotificationChannel,
  NotificationStatus,
  NotificationType,
} from './enums.js';
import { Counter } from './schemas/counter.schema.js';
import {
  Notification,
  NotificationDocument,
} from './schemas/notification.schema.js';

export interface CreateNotificationInput {
  userId: number;
  riskId?: number | null;
  type: NotificationType;
  channel: NotificationChannel;
  message: string;
}

@Injectable()
export class NotificationsService {
  private readonly logger = new Logger(NotificationsService.name);

  constructor(
    @InjectModel(Notification.name)
    private readonly notificationModel: Model<NotificationDocument>,
    @InjectModel(Counter.name)
    private readonly counterModel: Model<Counter>,
  ) {}

  /** Stores the notification, then "sends" it on its channel (simulated: logged). */
  async create(input: CreateNotificationInput): Promise<NotificationDocument> {
    const notification = await this.notificationModel.create({
      _id: await this.nextId(),
      userId: input.userId,
      riskId: input.riskId ?? null,
      type: input.type,
      channel: input.channel,
      message: input.message,
      status: NotificationStatus.PENDING,
    });
    return this.dispatch(notification);
  }

  findAll(userId?: number, unread?: boolean): Promise<NotificationDocument[]> {
    const filter: Record<string, unknown> = {};
    if (userId !== undefined) filter.userId = userId;
    if (unread) filter.read = false;
    return this.notificationModel.find(filter).sort({ _id: 1 }).exec();
  }

  async findOne(id: number): Promise<NotificationDocument> {
    const notification = await this.notificationModel.findById(id).exec();
    if (!notification) throw new NotFoundException(`Notification ${id} not found`);
    return notification;
  }

  async markAsRead(id: number): Promise<NotificationDocument> {
    const notification = await this.findOne(id);
    notification.read = true;
    return notification.save();
  }

  async remove(id: number): Promise<void> {
    const result = await this.notificationModel.deleteOne({ _id: id }).exec();
    if (result.deletedCount === 0) {
      throw new NotFoundException(`Notification ${id} not found`);
    }
  }

  private async dispatch(
    notification: NotificationDocument,
  ): Promise<NotificationDocument> {
    try {
      // Email / SMS / push providers are not connected: the delivery is simulated.
      this.logger.log(
        `[${notification.channel}] to user ${notification.userId}: ${notification.message}`,
      );
      notification.status = NotificationStatus.SENT;
      notification.sentAt = new Date();
    } catch (error) {
      notification.status = NotificationStatus.FAILED;
      notification.retryCount += 1;
      this.logger.error(`Notification ${notification._id} failed: ${String(error)}`);
    }
    return notification.save();
  }

  private async nextId(): Promise<number> {
    const counter = await this.counterModel
      .findOneAndUpdate(
        { _id: 'notification' },
        { $inc: { seq: 1 } },
        { upsert: true, returnDocument: 'after' },
      )
      .exec();
    return counter.seq;
  }
}
