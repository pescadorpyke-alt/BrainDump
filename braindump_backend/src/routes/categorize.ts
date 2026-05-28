import type { App } from '../index.js';
import { z } from 'zod';
import { notesBodySchema } from '../schemas/notes.js';

const responseSchema = z.object({
  categories: z.array(
    z.object({
      name: z.string(),
      notes: z.array(z.object({ id: z.string(), text: z.string() })),
    }),
  ),
});

const SYSTEM_PROMPT =
  'Você é um assistente de categorização de notas. Analise as notas fornecidas e agrupe-as em categorias apropriadas. ' +
  'Prefira estes nomes quando se encaixarem: Ideas, Tasks, Feelings, Reminders, Questions, Observations. ' +
  'Use outros nomes se o conteúdo pedir. Se uma nota não se encaixa em nenhuma categoria, coloque em "Miscellaneous". ' +
  'Retorne APENAS JSON válido sem markdown, sem código fence, exatamente neste schema: ' +
  '{ "categories": [ { "name": string, "notes": [ { "id": string, "text": string } ] } ] }';

export async function registerCategorizeRoutes(
  app: App,
  rateLimit: { max: number; timeWindow: string },
) {
  app.post(
    '/api/categorize',
    {
      schema: { body: notesBodySchema },
      config: { rateLimit },
    },
    async (request) => {
      const { notes } = request.body;

      const completion = await app.openai.chat.completions.create({
        model: 'gpt-4o-mini',
        messages: [
          { role: 'system', content: SYSTEM_PROMPT },
          { role: 'user', content: `Categorize estas notas: ${JSON.stringify(notes)}` },
        ],
        response_format: { type: 'json_object' },
        temperature: 0.3,
      });

      const raw = completion.choices[0]?.message.content ?? '{}';
      const parsed = responseSchema.parse(JSON.parse(raw));

      app.log.info({ categoriesCount: parsed.categories.length }, 'Notas categorizadas');
      return parsed;
    },
  );
}
