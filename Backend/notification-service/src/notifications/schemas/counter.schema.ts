import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';

/** Counter used to generate incremental numeric ids (MongoDB has no auto-increment). */
@Schema({ collection: 'counters', versionKey: false })
export class Counter {
  @Prop({ type: String })
  _id!: string;

  @Prop({ type: Number, default: 0 })
  seq!: number;
}

export const CounterSchema = SchemaFactory.createForClass(Counter);
