import type { FastifyInstance, FastifyPluginAsync } from 'fastify';
import fp from 'fastify-plugin';
import { timingSafeEqual } from 'crypto';

const PUBLIC_PATHS = new Set(['/health']);

function safeEqual(a: string, b: string): boolean {
  const ab = Buffer.from(a);
  const bb = Buffer.from(b);
  if (ab.length !== bb.length) return false;
  return timingSafeEqual(ab, bb);
}

const apiKeyPlugin: FastifyPluginAsync<{ apiKey: string }> = async (
  app: FastifyInstance,
  opts: { apiKey: string },
) => {
  app.addHook('onRequest', async (request, reply) => {
    if (PUBLIC_PATHS.has(request.url.split('?')[0] ?? '')) return;

    const header = request.headers['x-api-key'];
    const provided = Array.isArray(header) ? header[0] : header;

    if (!provided || !safeEqual(provided, opts.apiKey)) {
      reply.status(401).send({ error: 'unauthorized' });
    }
  });
};

export default fp(apiKeyPlugin, { name: 'api-key-auth' });
