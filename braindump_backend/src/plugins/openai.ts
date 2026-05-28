import type { FastifyInstance, FastifyPluginAsync } from 'fastify';
import fp from 'fastify-plugin';
import OpenAI from 'openai';

declare module 'fastify' {
  interface FastifyInstance {
    openai: OpenAI;
  }
}

const openaiPlugin: FastifyPluginAsync<{ apiKey: string }> = async (
  app: FastifyInstance,
  opts: { apiKey: string },
) => {
  app.decorate('openai', new OpenAI({ apiKey: opts.apiKey, timeout: 60_000 }));
};

export default fp(openaiPlugin, { name: 'openai-client' });
