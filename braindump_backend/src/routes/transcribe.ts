import type { App } from '../index.js';
import { toFile } from 'openai';

const ALLOWED_MIME = new Set([
  'audio/m4a',
  'audio/mp4',
  'audio/x-m4a',
  'audio/mpeg',
  'audio/mp3',
  'audio/wav',
  'audio/x-wav',
  'audio/webm',
  'audio/ogg',
]);

function extensionFor(mime: string): string {
  if (mime.includes('mpeg') || mime.includes('mp3')) return 'mp3';
  if (mime.includes('wav')) return 'wav';
  if (mime.includes('webm')) return 'webm';
  if (mime.includes('ogg')) return 'ogg';
  return 'm4a';
}

export async function registerTranscribeRoutes(
  app: App,
  rateLimit: { max: number; timeWindow: string },
) {
  app.post(
    '/api/transcribe',
    { config: { rateLimit } },
    async (request, reply) => {
      const data = await request.file();
      if (!data) {
        return reply.status(400).send({ error: 'missing_file' });
      }
      if (!ALLOWED_MIME.has(data.mimetype)) {
        return reply.status(415).send({ error: 'unsupported_media_type', mimetype: data.mimetype });
      }

      const buffer = await data.toBuffer();
      app.log.info({ size: buffer.length, mimetype: data.mimetype }, 'Iniciando transcrição');

      const file = await toFile(buffer, `audio.${extensionFor(data.mimetype)}`, {
        type: data.mimetype,
      });

      const transcription = await app.openai.audio.transcriptions.create({
        file,
        model: 'whisper-1',
        language: 'pt',
      });

      app.log.info('Transcrição concluída');
      return { text: transcription.text };
    },
  );
}
