import { Injectable } from '@nestjs/common';
import { config } from './config/configuration.js';

@Injectable()
export class AppService {
  getInfo() {
    return {
      app: {
        name: config.appName,
        version: '1.0.0',
        description: 'Microservice de notifications (Gestion Meteo)',
        team: 'Meteo-4SSA15-G4',
      },
    };
  }
}
