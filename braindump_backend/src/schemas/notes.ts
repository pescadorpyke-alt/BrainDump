import { z } from 'zod';

export const MAX_NOTE_TEXT = 5000;
export const MAX_NOTES_PER_REQUEST = 200;
export const MAX_TITLE = 200;

export const noteSchema = z.object({
  id: z.string().min(1).max(64),
  text: z.string().min(1).max(MAX_NOTE_TEXT),
});

export const noteExportSchema = z.object({
  text: z.string().min(1).max(MAX_NOTE_TEXT),
  createdAt: z.number().int().nonnegative(),
});

export const noteRowSchema = z.object({
  id: z.string().min(1).max(64),
  text: z.string().min(1).max(MAX_NOTE_TEXT),
  folderId: z.string().max(64).optional(),
  isPinned: z.boolean(),
  createdAt: z.number().int().nonnegative(),
});

export const notesBodySchema = z.object({
  notes: z.array(noteSchema).min(1).max(MAX_NOTES_PER_REQUEST),
});

export const exportNotesBodySchema = z.object({
  notes: z.array(noteExportSchema).min(1).max(MAX_NOTES_PER_REQUEST),
});

export const createDocBodySchema = z.object({
  title: z.string().min(1).max(MAX_TITLE),
  notes: z.array(noteExportSchema).min(1).max(MAX_NOTES_PER_REQUEST),
});

export const createSheetBodySchema = z.object({
  name: z.string().min(1).max(MAX_TITLE),
});

export const driveFilesQuerySchema = z.object({
  type: z.enum(['all', 'sheet', 'doc']).default('all'),
});

export const documentIdParamSchema = z.object({
  documentId: z.string().min(1).max(128),
});

export const spreadsheetIdParamSchema = z.object({
  spreadsheetId: z.string().min(1).max(128),
});

export const sheetRowParamsSchema = z.object({
  spreadsheetId: z.string().min(1).max(128),
  noteId: z.string().min(1).max(64),
});

export type Note = z.infer<typeof noteSchema>;
export type NoteExport = z.infer<typeof noteExportSchema>;
export type NoteRow = z.infer<typeof noteRowSchema>;
