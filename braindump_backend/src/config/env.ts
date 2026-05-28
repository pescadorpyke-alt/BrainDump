import { z } from 'zod';

const envSchema = z.object({
  NODE_ENV: z.enum(['development', 'production', 'test']).default('development'),
  PORT: z.coerce.number().int().positive().default(3000),
  HOST: z.string().default('0.0.0.0'),

  OPENAI_API_KEY: z.string().min(1, 'OPENAI_API_KEY é obrigatório'),
  GOOGLE_SERVICE_ACCOUNT_PATH: z.string().default('./service-account.json'),

  API_KEY: z.string().min(16, 'API_KEY deve ter pelo menos 16 caracteres'),
  ALLOWED_ORIGINS: z
    .string()
    .default('')
    .transform((s) => s.split(',').map((o) => o.trim()).filter(Boolean)),

  RATE_LIMIT_MAX: z.coerce.number().int().positive().default(100),
  RATE_LIMIT_WINDOW: z.string().default('1 minute'),
  RATE_LIMIT_LLM_MAX: z.coerce.number().int().positive().default(20),
  RATE_LIMIT_LLM_WINDOW: z.string().default('1 minute'),
});

export type Env = z.infer<typeof envSchema>;

let cached: Env | null = null;

export function loadEnv(): Env {
  if (cached) return cached;
  const parsed = envSchema.safeParse(process.env);
  if (!parsed.success) {
    const issues = parsed.error.issues
      .map((i) => `  - ${i.path.join('.')}: ${i.message}`)
      .join('\n');
    console.error(`Variáveis de ambiente inválidas:\n${issues}`);
    process.exit(1);
  }
  cached = parsed.data;
  return cached;
}
