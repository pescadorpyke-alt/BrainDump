# Braindump Backend

Servidor Node.js + TypeScript (Fastify 4) para o app Braindump.

## Setup

```bash
npm install
cp .env.example .env
# edite .env: API_KEY (obrigatório), OPENAI_API_KEY, ALLOWED_ORIGINS
```

Coloque o `service-account.json` do Google Cloud na raiz do `braindump_backend/` (ou aponte `GOOGLE_SERVICE_ACCOUNT_PATH`).

```bash
npm run dev      # tsx watch
npm run build && npm start
```

## Segurança

- **Auth obrigatória** em todas as rotas (exceto `/health`): header `X-API-Key: <API_KEY>`.
- **CORS** restrito a `ALLOWED_ORIGINS`. Sem origins, requisições cross-origin são bloqueadas.
- **Rate-limit** global (`RATE_LIMIT_MAX` / `RATE_LIMIT_WINDOW`) e mais agressivo nas rotas que pagam OpenAI (`/api/categorize`, `/api/transcribe`).
- **Helmet** para headers de segurança HTTP.
- **Validação Zod** em todos os bodies, params e querystrings.

A Service Account é compartilhada entre todas as requisições — qualquer cliente autenticado pode operar sobre qualquer Doc/Sheet que ela tenha acesso. Mantenha o `API_KEY` secreto e gire periodicamente.

## Variáveis de ambiente

Validadas no boot por Zod (`src/config/env.ts`). Faltando ou inválidas, o processo encerra.

| Var | Obrig. | Default | Descrição |
|-----|--------|---------|-----------|
| `NODE_ENV` | | `development` | `production` desliga `pino-pretty` |
| `PORT` | | `3000` | |
| `HOST` | | `0.0.0.0` | |
| `OPENAI_API_KEY` | sim | | |
| `GOOGLE_SERVICE_ACCOUNT_PATH` | | `./service-account.json` | Validado no boot |
| `API_KEY` | sim | | Min. 16 chars. Compartilhe com o app via build config segura |
| `ALLOWED_ORIGINS` | | (vazio) | CSV. Vazio = nenhum cross-origin permitido |
| `RATE_LIMIT_MAX` / `_WINDOW` | | `100` / `1 minute` | Global |
| `RATE_LIMIT_LLM_MAX` / `_WINDOW` | | `20` / `1 minute` | Categorize/transcribe |

## Rotas

Todas exigem `X-API-Key`. Health é pública.

| Método | Rota | Descrição |
|--------|------|-----------|
| GET    | `/health` | Health check |
| POST   | `/api/categorize` | Categoriza notas (GPT-4o-mini) |
| POST   | `/api/transcribe` | Transcreve áudio (Whisper). Multipart, até 25MB, MIME audio/* |
| GET    | `/api/drive/files?type=all\|sheet\|doc` | Lista arquivos do Drive |
| POST   | `/api/drive/sheets` | Cria nova planilha (`{ name }`) |
| POST   | `/api/sheets/:id/rows` | Adiciona linha (nota) |
| GET    | `/api/sheets/:id/rows` | Lê linhas |
| DELETE | `/api/sheets/:id/rows/:noteId` | Remove linha |
| GET    | `/api/docs/:id/content` | Lê conteúdo de um Doc |
| POST   | `/api/docs/:id/append` | Anexa notas a um Doc |
| POST   | `/api/docs` | Cria novo Doc com notas |

## Estrutura

```
src/
  config/env.ts         # Validação Zod das envs
  plugins/
    auth.ts             # Hook X-API-Key (timing-safe)
    google.ts           # Decorator app.google (drive/sheets/docs)
    openai.ts           # Decorator app.openai
  schemas/notes.ts      # Schemas Zod compartilhados
  routes/
    categorize.ts
    transcribe.ts
    drive.ts
    sheets.ts
    docs.ts
  index.ts              # Bootstrap
```
