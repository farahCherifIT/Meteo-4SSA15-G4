import { Injectable, Logger } from '@nestjs/common';
import { EurekaService } from '../eureka/eureka.service.js';

export interface UserSummary {
  id: number;
  email?: string;
}

/** Calls user-service, discovered through Eureka. */
@Injectable()
export class UsersClient {
  private readonly logger = new Logger(UsersClient.name);

  constructor(private readonly eureka: EurekaService) {}

  /** Users who follow the city (favorite) and accept notifications. */
  async findSubscribersByCity(cityId: number): Promise<UserSummary[]> {
    const attempts = 4;
    let lastError: unknown;
    for (let attempt = 1; attempt <= attempts; attempt++) {
      try {
        return await this.fetchSubscribers(cityId);
      } catch (error) {
        lastError = error;
        this.logger.warn(
          `user-service lookup failed (attempt ${attempt}/${attempts}): ${String(error)}`,
        );
        if (attempt < attempts) {
          await new Promise((resolve) => setTimeout(resolve, 2000));
        }
      }
    }
    throw lastError;
  }

  private async fetchSubscribers(cityId: number): Promise<UserSummary[]> {
    const base = this.eureka.getBaseUrl('user-service');
    if (!base) {
      throw new Error('user-service not found in Eureka');
    }
    const response = await fetch(`${base}/users/subscribers/city/${cityId}`, {
      signal: AbortSignal.timeout(5000),
    });
    if (!response.ok) {
      throw new Error(`user-service answered ${response.status}`);
    }
    const users = (await response.json()) as UserSummary[];
    this.logger.log(`${users.length} subscriber(s) for city ${cityId}`);
    return users;
  }
}
