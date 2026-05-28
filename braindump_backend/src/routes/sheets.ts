import type { App } from '../index.js';
import {
  noteRowSchema,
  sheetRowParamsSchema,
  spreadsheetIdParamSchema,
} from '../schemas/notes.js';

export async function registerSheetsRoutes(app: App) {
  app.post(
    '/api/sheets/:spreadsheetId/rows',
    {
      schema: { params: spreadsheetIdParamSchema, body: noteRowSchema },
    },
    async (request) => {
      const { spreadsheetId } = request.params;
      const { id, text, folderId, isPinned, createdAt } = request.body;

      const date = new Date(createdAt).toLocaleString('pt-BR');

      await app.google.sheets.spreadsheets.values.append({
        spreadsheetId,
        range: 'Notas!A:E',
        valueInputOption: 'RAW',
        insertDataOption: 'INSERT_ROWS',
        requestBody: {
          values: [[id, text, folderId ?? '', isPinned ? 'sim' : 'não', date]],
        },
      });

      return { success: true };
    },
  );

  app.get(
    '/api/sheets/:spreadsheetId/rows',
    { schema: { params: spreadsheetIdParamSchema } },
    async (request) => {
      const { spreadsheetId } = request.params;

      const res = await app.google.sheets.spreadsheets.values.get({
        spreadsheetId,
        range: 'Notas!A2:E',
      });

      const rows = (res.data.values ?? []).map((row) => ({
        id: row[0] ?? '',
        text: row[1] ?? '',
        folderId: row[2] || null,
        isPinned: row[3] === 'sim',
        createdAt: row[4] ?? '',
      }));

      return { rows };
    },
  );

  app.delete(
    '/api/sheets/:spreadsheetId/rows/:noteId',
    { schema: { params: sheetRowParamsSchema } },
    async (request, reply) => {
      const { spreadsheetId, noteId } = request.params;

      const res = await app.google.sheets.spreadsheets.values.get({
        spreadsheetId,
        range: 'Notas!A:A',
      });

      const rows = res.data.values ?? [];
      const rowIndex = rows.findIndex((r) => r[0] === noteId);

      if (rowIndex === -1) {
        return reply.status(404).send({ error: 'note_not_found' });
      }

      const spreadsheet = await app.google.sheets.spreadsheets.get({ spreadsheetId });
      const sheetId = spreadsheet.data.sheets?.[0]?.properties?.sheetId ?? 0;

      await app.google.sheets.spreadsheets.batchUpdate({
        spreadsheetId,
        requestBody: {
          requests: [
            {
              deleteDimension: {
                range: {
                  sheetId,
                  dimension: 'ROWS',
                  startIndex: rowIndex,
                  endIndex: rowIndex + 1,
                },
              },
            },
          ],
        },
      });

      return { success: true };
    },
  );
}
