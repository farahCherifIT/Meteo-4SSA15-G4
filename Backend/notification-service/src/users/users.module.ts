import { Module } from '@nestjs/common';
import { EurekaModule } from '../eureka/eureka.module.js';
import { UsersClient } from './users-client.service.js';

@Module({
  imports: [EurekaModule],
  providers: [UsersClient],
  exports: [UsersClient],
})
export class UsersModule {}
