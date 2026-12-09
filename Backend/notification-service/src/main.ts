import { NestFactory } from '@nestjs/core';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { AppModule } from './app.module.js';
import { config } from './config/configuration.js';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  app.enableShutdownHooks();

  // Swagger JSON under /notifications so the Gateway route /notifications/** serves it
  const document = SwaggerModule.createDocument(
    app,
    new DocumentBuilder()
      .setTitle('notification-service')
      .setDescription('Notifications (Gestion Meteo)')
      .setVersion('1.0.0')
      .build(),
  );
  SwaggerModule.setup('notifications/swagger', app, document, {
    jsonDocumentUrl: 'notifications/v3/api-docs',
  });

  await app.listen(config.port);
}
await bootstrap();
