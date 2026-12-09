import { Injectable, Logger, OnModuleDestroy, OnModuleInit } from '@nestjs/common';
import eurekaPkg from 'eureka-js-client';
import { config } from '../config/configuration.js';

const { Eureka } = eurekaPkg;

/** Registers notification-service in Eureka and discovers the other services. */
@Injectable()
export class EurekaService implements OnModuleInit, OnModuleDestroy {
  private readonly logger = new Logger(EurekaService.name);
  private client: any;
  private readyPromise: Promise<void> = Promise.resolve();

  onModuleInit(): void {
    if (!config.eureka.enabled) {
      this.logger.warn('Eureka registration disabled (EUREKA_ENABLED=false)');
      return;
    }
    const host = config.host;
    const port = config.port;
    const appName = config.appName;
    this.client = new Eureka({
      instance: {
        app: appName,
        instanceId: `${host}:${appName}:${port}`,
        hostName: host,
        ipAddr: host,
        port: { $: port, '@enabled': true },
        vipAddress: appName,
        statusPageUrl: `http://${host}:${port}/info`,
        healthCheckUrl: `http://${host}:${port}/health`,
        homePageUrl: `http://${host}:${port}/`,
        dataCenterInfo: {
          '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',
          name: 'MyOwn',
        },
      },
      eureka: {
        host: config.eureka.host,
        port: config.eureka.port,
        servicePath: '/eureka/apps/',
        maxRetries: 10,
        requestRetryDelay: 5000,
      },
      // Eureka is secured with HTTP Basic (admin / admin123)
      requestMiddleware: (requestOpts: any, done: (opts: any) => void) => {
        requestOpts.auth = {
          user: config.eureka.user,
          password: config.eureka.password,
        };
        done(requestOpts);
      },
    });
    this.client.logger.level('warn');
    // ready = registered AND first registry fetched (or 20 s at most)
    this.readyPromise = new Promise<void>((resolve) => {
      const timer = setTimeout(() => {
        this.logger.warn('Eureka not ready after 20 s, continuing anyway');
        resolve();
      }, 20000);
      this.client.start((error: unknown) => {
        clearTimeout(timer);
        if (error) {
          this.logger.error(`Eureka registration failed: ${String(error)}`);
        } else {
          this.logger.log(`Registered in Eureka as ${appName.toUpperCase()}`);
        }
        resolve();
      });
    });
  }

  /** Resolves when the registry is loaded, so discovery lookups can work. */
  ready(): Promise<void> {
    return this.readyPromise;
  }

  onModuleDestroy(): void {
    this.client?.stop();
  }

  /** Base URL of an UP instance of the service, or null if Eureka knows none. */
  getBaseUrl(appId: string): string | null {
    if (!this.client) return null;
    const instances: any[] = this.client.getInstancesByAppId(appId.toUpperCase()) ?? [];
    const up = instances.find((i) => i.status === 'UP') ?? instances[0];
    if (!up) return null;
    return `http://${up.ipAddr ?? up.hostName}:${up.port?.$}`;
  }
}
