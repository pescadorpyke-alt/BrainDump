import 'dotenv/config';
import Fastify from 'fastify';
import cors from '@fastify/cors';
import multipart from '@fastify/multipart';
import rateLimit from '@fastify/rate-limit';
import helmet from '@fastify/helmet';
import {
  serializerCompiler,
  validatorCompiler,
  type ZodTypeProvider,
} from 'fastify-type-provider-zod';
import { ZodError } from 'zod';

import { loadEnv } from './config/env.js';
import apiKeyAuth from './plugins/auth.js';
import googleClients from './plugins/google.js';
import openaiClient from './plugins/openai.js';

import { registerCategorizeRoutes } from './routes/categorize.js';
import { registerTranscribeRoutes } from './routes/transcribe.js';
import { registerDriveRoutes } from './routes/drive.js';
import { registerSheetsRoutes } from './routes/sheets.js';
import { registerDocsRoutes } from './routes/docs.js';

const env = loadEnv();
const isDev = env.NODE_ENV !== 'production';

const app = Fastify({
  logger: isDev
    ? { transport: { target: 'pino-pretty', options: { colorize: true } } }
    : { level: 'info' },
  bodyLimit: 1 * 1024 * 1024, // 1MB para JSON; uploads usam multipart limit
}).withTypeProvider<ZodTypeProvider>();

app.setValidatorCompiler(validatorCompiler);
app.setSerializerCompiler(serializerCompiler);

await app.register(helmet, { contentSecurityPolicy: false });

await app.register(cors, {
  origin: env.ALLOWED_ORIGINS.length > 0 ? env.ALLOWED_ORIGINS : false,
  credentials: true,
});

await app.register(rateLimit, {
  global: true,
  max: env.RATE_LIMIT_MAX,
  timeWindow: env.RATE_LIMIT_WINDOW,
  allowList: ['127.0.0.1'],
});

await app.register(multipart, {
  limits: { fileSize: 25 * 1024 * 1024, files: 1 },
});

await app.register(googleClients, { keyFile: env.GOOGLE_SERVICE_ACCOUNT_PATH });
await app.register(openaiClient, { apiKey: env.OPENAI_API_KEY });
await app.register(apiKeyAuth, { apiKey: env.API_KEY });

app.setErrorHandler((error, request, reply) => {
  // fastify-type-provider-zod v1 entrega o ZodError em error.validation.
  const zodIssues =
    error.validation instanceof ZodError
      ? error.validation.issues
      : Array.isArray(error.validation)
        ? error.validation
        : null;
  if (zodIssues) {
    return reply.status(400).send({ error: 'validation_error', issues: zodIssues });
  }
  if (error.statusCode === 429) {
    return reply.status(429).send({ error: 'rate_limited' });
  }
  request.log.error({ err: error, url: request.url }, 'Request failed');
  const status = error.statusCode && error.statusCode >= 400 ? error.statusCode : 500;
  return reply.status(status).send({ error: 'internal_error' });
});

app.get('/health', { config: { rateLimit: false } }, async () => ({
  status: 'ok',
  timestamp: new Date().toISOString(),
}));

await registerCategorizeRoutes(app, {
  max: env.RATE_LIMIT_LLM_MAX,
  timeWindow: env.RATE_LIMIT_LLM_WINDOW,
});
await registerTranscribeRoutes(app, {
  max: env.RATE_LIMIT_LLM_MAX,
  timeWindow: env.RATE_LIMIT_LLM_WINDOW,
});
await registerDriveRoutes(app);
await registerSheetsRoutes(app);
await registerDocsRoutes(app);

try {
  await app.listen({ port: env.PORT, host: env.HOST });
  app.log.info(`Braindump backend rodando em http://${env.HOST}:${env.PORT}`);
} catch (err) {
  app.log.error(err);
  process.exit(1);
}

const shutdown = async (signal: string) => {
  app.log.info({ signal }, 'Encerrando...');
  try {
    await app.close();
    process.exit(0);
  } catch (err) {
    app.log.error(err);
    process.exit(1);
  }
};

process.on('SIGTERM', () => void shutdown('SIGTERM'));
process.on('SIGINT', () => void shutdown('SIGINT'));

export type App = typeof app;
