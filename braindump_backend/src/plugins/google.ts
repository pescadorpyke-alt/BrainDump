import type { FastifyInstance, FastifyPluginAsync } from 'fastify';
import fp from 'fastify-plugin';
import { google, type docs_v1, type drive_v3, type sheets_v4 } from 'googleapis';
import { JWT } from 'google-auth-library';
import path from 'path';
import { fileURLToPath } from 'url';
import { access } from 'fs/promises';

const SCOPES = [
  'https://www.googleapis.com/auth/drive',
  'https://www.googleapis.com/auth/spreadsheets',
  'https://www.googleapis.com/auth/documents',
];

declare module 'fastify' {
  interface FastifyInstance {
    google: {
      drive: drive_v3.Drive;
      sheets: sheets_v4.Sheets;
      docs: docs_v1.Docs;
    };
  }
}

const googlePlugin: FastifyPluginAsync<{ keyFile: string }> = async (
  app: FastifyInstance,
  opts: { keyFile: string },
) => {
  const __dirname = path.dirname(fileURLToPath(import.meta.url));
  const resolved = path.resolve(__dirname, '../../', opts.keyFile);

  try {
    await access(resolved);
  } catch {
    throw new Error(`Service account não encontrada em ${resolved}`);
  }

  const auth = new JWT({ keyFile: resolved, scopes: SCOPES });

  app.decorate('google', {
    drive: google.drive({ version: 'v3', auth }),
    sheets: google.sheets({ version: 'v4', auth }),
    docs: google.docs({ version: 'v1', auth }),
  });
};

export default fp(googlePlugin, { name: 'google-clients' });
