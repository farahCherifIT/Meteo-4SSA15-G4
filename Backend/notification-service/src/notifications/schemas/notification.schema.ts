import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';
import {
  NotificationChannel,
  NotificationStatus,
  NotificationType,
} from '../enums.js';

export type NotificationDocument = HydratedDocument<Notification>;

/** Notification(id, userId, riskId, ...) - userId and riskId are references by identifier. */
@Schema({
  collection: 'notifications',
  versionKey: false,
  timestamps: { createdAt: true, updatedAt: false },
  toJSON: {
    transform: (_doc: unknown, ret: Record<string, unknown>) => {
      ret.id = ret._id;
      delete ret._id;
      return ret;
    },
  },
})
export class Notification {
  @Prop({ type: Number })
  _id!: number;

  // Reference to User (user-service)
  @Prop({ type: Number, required: true, index: true })
  userId!: number;

  // Reference to Risk (risque-service), only for RISK_DETECTED
  @Prop({ type: Number, default: null })
  riskId!: number | null;

  @Prop({ type: String, enum: Object.values(NotificationType), required: true })
  type!: NotificationType;

  @Prop({ type: String, enum: Object.values(NotificationChannel), required: true })
  channel!: NotificationChannel;

  @Prop({ type: String, required: true })
  message!: string;

  @Prop({
    type: String,
    enum: Object.values(NotificationStatus),
    default: NotificationStatus.PENDING,
  })
  status!: NotificationStatus;

  @Prop({ type: Number, default: 0 })
  retryCount!: number;

  @Prop({ type: Boolean, default: false })
  read!: boolean;

  @Prop({ type: Date, default: null })
  sentAt!: Date | null;
}

export const NotificationSchema = SchemaFactory.createForClass(Notification);
