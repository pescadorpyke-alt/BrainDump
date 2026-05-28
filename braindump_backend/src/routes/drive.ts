import type { App } from '../index.js';
import { createSheetBodySchema, driveFilesQuerySchema } from '../schemas/notes.js';

export async function registerDriveRoutes(app: App) {
  app.get(
    '/api/drive/files',
    { schema: { querystring: driveFilesQuerySchema } },
    async (request) => {
      const { type } = request.query;

      const mimeTypes: string[] = [];
      if (type === 'sheet' || type === 'all')
        mimeTypes.push('application/vnd.google-apps.spreadsheet');
      if (type === 'doc' || type === 'all')
        mimeTypes.push('application/vnd.google-apps.document');

      const q = mimeTypes.map((m) => `mimeType='${m}'`).join(' or ');

      const res = await app.google.drive.files.list({
        q,
        fields: 'files(id, name, mimeType, modifiedTime)',
        orderBy: 'modifiedTime desc',
        pageSize: 50,
      });

      const files = (res.data.files ?? []).map((f) => ({
        id: f.id ?? '',
        name: f.name ?? '',
        type: f.mimeType?.includes('spreadsheet') ? 'sheet' : 'doc',
        modifiedTime: f.modifiedTime ?? '',
      }));

      return { files };
    },
  );

  app.post(
    '/api/drive/sheets',
    { schema: { body: createSheetBodySchema } },
    async (request) => {
      const { name } = request.body;

      const res = await app.google.sheets.spreadsheets.create({
        requestBody: {
          properties: { title: name },
          sheets: [
            {
              properties: {
                title: 'Notas',
                gridProperties: { rowCount: 1000, columnCount: 5 },
              },
            },
          ],
        },
      });

      const id = res.data.spreadsheetId ?? '';

      await app.google.sheets.spreadsheets.values.update({
        spreadsheetId: id,
        range: 'Notas!A1:E1',
        valueInputOption: 'RAW',
        requestBody: { values: [['ID', 'Texto', 'Pasta', 'Fixada', 'Criada em']] },
      });

      app.log.info({ id, name }, 'Planilha criada');
      return { id, name, url: `https://docs.google.com/spreadsheets/d/${id}` };
    },
  );
}
