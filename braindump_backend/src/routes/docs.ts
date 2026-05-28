import type { App } from '../index.js';
import {
  createDocBodySchema,
  documentIdParamSchema,
  exportNotesBodySchema,
} from '../schemas/notes.js';

function brazilianDate(d: Date = new Date()): string {
  return d.toLocaleDateString('pt-BR');
}

export async function registerDocsRoutes(app: App) {
  app.get(
    '/api/docs/:documentId/content',
    { schema: { params: documentIdParamSchema } },
    async (request) => {
      const { documentId } = request.params;

      const res = await app.google.docs.documents.get({ documentId });

      const content = res.data.body?.content ?? [];
      const paragraphs: string[] = [];

      for (const element of content) {
        if (element.paragraph) {
          const text =
            element.paragraph.elements?.map((e) => e.textRun?.content ?? '').join('') ?? '';
          const trimmed = text.trim();
          if (trimmed) paragraphs.push(trimmed);
        }
      }

      return {
        title: res.data.title ?? '',
        paragraphs,
        fullText: paragraphs.join('\n'),
      };
    },
  );

  app.post(
    '/api/docs/:documentId/append',
    {
      schema: { params: documentIdParamSchema, body: exportNotesBodySchema },
    },
    async (request) => {
      const { documentId } = request.params;
      const { notes } = request.body;

      const docRes = await app.google.docs.documents.get({ documentId });
      const endIndex = docRes.data.body?.content?.at(-1)?.endIndex ?? 1;

      const separator = `\n\n--- Exportado pelo Braindump em ${brazilianDate()} ---\n\n`;
      const content = notes.map((n) => n.text).join('\n\n');
      const textToInsert = separator + content + '\n';

      await app.google.docs.documents.batchUpdate({
        documentId,
        requestBody: {
          requests: [
            { insertText: { location: { index: endIndex - 1 }, text: textToInsert } },
          ],
        },
      });

      return { success: true, inserted: notes.length };
    },
  );

  app.post(
    '/api/docs',
    { schema: { body: createDocBodySchema } },
    async (request) => {
      const { title, notes } = request.body;

      const created = await app.google.docs.documents.create({
        requestBody: { title },
      });

      const documentId = created.data.documentId ?? '';
      const header = `Braindump — ${title}\nExportado em ${brazilianDate()}\n\n`;
      const content = notes.map((n) => n.text).join('\n\n');

      await app.google.docs.documents.batchUpdate({
        documentId,
        requestBody: {
          requests: [{ insertText: { location: { index: 1 }, text: header + content } }],
        },
      });

      app.log.info({ documentId, title }, 'Documento criado');
      return { id: documentId, url: `https://docs.google.com/document/d/${documentId}` };
    },
  );
}
