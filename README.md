# BrainDump

App Android de captura rápida de notas — texto, voz (com transcrição IA), canvas
infinito, documentos com Markdown, wikilinks/backlinks, busca, lembretes e
sincronização opcional via Firebase. Banco local criptografado (SQLCipher).

Monorepo: app Android (Kotlin + Jetpack Compose) + backend Node/TypeScript
(Fastify) que faz proxy seguro para OpenAI (transcrição/categorização) e Google
APIs (Docs/Sheets/Drive).

## Stack

**App** — Kotlin · Jetpack Compose · Material 3 · Hilt · Room (+SQLCipher) ·
Retrofit/OkHttp · WorkManager · Firebase (Auth/Firestore/RTDB) · Coil ·
Markwon · Google Play Billing · ML Kit (OCR on-device).

**Backend** — Node 20 · TypeScript · Fastify 4 · Zod · googleapis · OpenAI SDK.
Veja [`braindump_backend/README.md`](braindump_backend/README.md).

## Arquitetura

```
app/src/main/java/com/example/braindump/
  core/            Constantes globais
  data/
    local/         Room (DAOs, Entities, CryptoManager, DataStore)
    datasource/    Local/Remote data sources (Folder)
    mapper/        Entity ↔ Domain ↔ DTO
    repository/    Implementações (*Impl)
    serialization/ NoteJsonSerializer (backup/export canônico)
    remote/        Retrofit services + DTOs
    worker/        WorkManager (BackupWorker, DriveBackupWorker, BaseBackupWorker)
  domain/
    model/         Modelos puros (Note, Folder, User, CanvasItem...)
    repository/    Interfaces de repositório
    usecase/       Casos de uso (PasswordUnlock, AutoContinueList, ...)
  di/              Módulos Hilt (Database, Network, Firebase, Repository, Coroutine)
  navigation/      sealed Route + NavGraph
  ui/<feature>/    Screen + ViewModel por feature, com components/ por tela
  security/        PanicManager, SessionManager, ShakeDetector
  billing/ biometric/ reminder/ widget/ quicksettings/
```

Padrão MVVM + Clean-ish: `ui → domain ← data`. Repositórios atrás de interfaces
(`@Binds` no `RepositoryModule`), o que destrava testes JVM com fakes.

## Setup

### Pré-requisitos
- Android Studio (JDK 21 embutido) ou JDK 21 + Android SDK 35
- Node 20+ (apenas se for rodar o backend)

### 1. Firebase config
O `app/google-services.json` **não** está versionado (contém a API key do
projeto). Baixe o seu do [Firebase Console](https://console.firebase.google.com/)
e coloque em `app/`. Use [`app/google-services.json.example`](app/google-services.json.example)
como referência da estrutura.

### 2. Chave do backend (opcional — transcrição/categorização IA)
Crie um `gradle.properties` local com a chave compartilhada com o backend:
```properties
BACKEND_API_KEY=<mesmo hex de 32 bytes do .env do backend>
```

### 3. Build
```bash
./gradlew assembleDebug      # APK debug
./gradlew testDebugUnitTest  # testes JVM
```

## Testes

Testes JVM (sem device) em `app/src/test/`:
```bash
./gradlew testDebugUnitTest
```
Cobrem use cases puros (`HashNotePassword`, `AutoContinueList`,
`GetOrCreateDailyNote`) e o `NoteJsonSerializer`.

## Funcionalidades

- Captura rápida: digitação, voz (transcrição IA via backend), shake, widget,
  Quick Settings tile, share target (texto + imagem com OCR)
- Editor Markdown com toolbar, autosave, undo/redo, atalhos de teclado,
  histórico de versões, senha por nota
- Wikilinks `[[nota]]` + backlinks + grafo de conexões
- Canvas infinito (stickies, texto, imagem, checklist)
- Pastas, tags coloridas, busca (SQL + fuzzy), lembretes com dashboard
- Lixeira (soft-delete 30 dias), backup local + para pasta SAF
- Temas e estilos visuais (default, cyberpunk, hackerman, escritor, windows 2000)
- Segurança: banco criptografado (SQLCipher), modo de queima (panic wipe),
  biometria, modo isca

## Licença

Projeto pessoal. Sem licença definida.
