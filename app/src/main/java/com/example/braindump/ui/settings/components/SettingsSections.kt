package com.example.braindump.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

/**
 * Seções "tail" de SettingsScreen extraídas — eram blocos inline na função
 * principal. Cada seção recebe só os callbacks/estado que precisa, o que
 * deixa SettingsScreen mais legível e cada seção testável em isolamento.
 */

@Composable
fun DataExportImportSection(
    onExportTxt: () -> Unit,
    onExportJson: () -> Unit,
    onImportFile: () -> Unit,
    onImportEnex: () -> Unit,
    onImportNotion: () -> Unit
) {
    SettingsSectionLabel("dados")
    SettingsActionItem("exportar como .txt",          "uma nota por bloco, separadas por ---",     onExportTxt)
    SettingsDivider()
    SettingsActionItem("exportar como .json",         "formato estruturado com todos os campos",   onExportJson)
    SettingsDivider()
    SettingsActionItem("importar arquivo",            "aceita .txt ou .json exportados pelo app",  onImportFile)
    SettingsDivider()
    SettingsActionItem("importar do Evernote (.enex)", "converte notas do Evernote para o BrainDump", onImportEnex)
    SettingsDivider()
    SettingsActionItem("importar do Notion (.zip)",   "importa export de markdown do Notion",      onImportNotion)
}

@Composable
fun BackupSection(
    isPro: Boolean,
    backupFolderUri: String?,
    backupEnabled: Boolean,
    onNavigateToPaywall: () -> Unit,
    onPickFolder: () -> Unit,
    onToggleDriveBackup: () -> Unit
) {
    SettingsSectionLabel("backup automático")

    if (!isPro) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToPaywall() }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("backup para pasta externa", color = TextPrimary,   fontSize = 14.sp, fontFamily = DmSans)
                Spacer(Modifier.height(2.dp))
                Text("salva JSON diário em qualquer pasta", color = TextSecondary, fontSize = 12.sp, fontFamily = DmSans)
            }
            Icon(Icons.Default.Lock, null, tint = Accent, modifier = Modifier.size(16.dp))
        }
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPickFolder() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("selecionar pasta", color = TextPrimary, fontSize = 14.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text(
                if (backupFolderUri != null) "pasta configurada ✓" else "nenhuma pasta selecionada",
                color = if (backupFolderUri != null) Accent else TextSecondary,
                fontSize = 12.sp,
                fontFamily = DmSans
            )
        }
        Icon(Icons.Default.FolderOpen, null, tint = TextTertiary, modifier = Modifier.size(16.dp))
    }
    SettingsDivider()
    SettingsToggleItem(
        title    = "ativar backup diário",
        subtitle = "executa automaticamente todo dia",
        checked  = backupEnabled,
        onToggle = { if (backupFolderUri != null) onToggleDriveBackup() }
    )
}

@Composable
fun SecuritySection(
    onNavigateToTrash: () -> Unit,
    onNavigateToPanic: () -> Unit,
    onBackupNow: () -> Unit,
    onNavigateToReminders: (() -> Unit)? = null
) {
    SettingsSectionLabel("segurança")
    SettingsActionItem("lixeira",            "notas excluídas ficam 30 dias aqui", onNavigateToTrash)
    SettingsDivider()
    SettingsActionItem("modo de queima",     "apaga tudo em emergências",          onNavigateToPanic)
    SettingsDivider()
    SettingsActionItem("fazer backup agora", "salva .json em Braindump/backups",   onBackupNow)
    if (onNavigateToReminders != null) {
        SettingsDivider()
        SettingsActionItem("lembretes ativos",   "veja todos os lembretes agendados", onNavigateToReminders)
    }
}

@Composable
fun AccountSection(
    email: String?,
    onLogout: () -> Unit
) {
    SettingsSectionLabel("conta")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            @Suppress("TextLiteralCorrection")
            Text(text = email ?: "não logado", color = TextPrimary, fontSize = 14.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text(text = "email da conta", color = TextSecondary, fontSize = 12.sp, fontFamily = DmSans)
        }
        TextButton(onClick = onLogout, contentPadding = PaddingValues(horizontal = 8.dp)) {
            Text("sair", color = Danger, fontSize = 14.sp, fontFamily = DmSans)
        }
    }
}

@Composable
fun DevModeSection(
    devProOverride: Boolean,
    onToggleDevPro: () -> Unit
) {
    SettingsSectionLabel("dev mode")
    SettingsToggleItem(
        title    = "simular Pro",
        subtitle = "ativa recursos Pro sem assinatura real",
        checked  = devProOverride,
        onToggle = onToggleDevPro
    )
    SettingsDivider()
    Text(
        "visível apenas em builds DEBUG. não aparece na versão de produção.",
        color      = TextTertiary,
        fontSize   = 11.sp,
        fontFamily = DmSans,
        lineHeight = 16.sp,
        modifier   = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
fun ProBannerSection(
    isPro: Boolean,
    onNavigateToPaywall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToPaywall() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("braindump pro", color = TextPrimary, fontSize = 15.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text(
                if (isPro) "assinatura ativa" else "histórico, senha, PDF e mais",
                color = TextSecondary, fontSize = 12.sp, fontFamily = DmSans
            )
        }
        if (isPro) {
            Text("PRO ✓", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DmSans)
        } else {
            Text("assinar", color = Accent, fontSize = 13.sp, fontFamily = DmSans)
        }
    }
}

@Composable
fun BehaviorSection(
    sortByOldest: Boolean,
    hapticEnabled: Boolean,
    captureShake: Boolean,
    onToggleSort: () -> Unit,
    onToggleHaptic: () -> Unit,
    onToggleCaptureShake: () -> Unit
) {
    SettingsSectionLabel("comportamento")
    SettingsToggleItem("ordenar do mais antigo", "inverte a ordem da lista de notas", sortByOldest, onToggleSort)
    SettingsDivider()
    SettingsToggleItem("feedback háptico",       "vibração ao deletar uma nota",      hapticEnabled, onToggleHaptic)
    SettingsDivider()
    SettingsToggleItem("captura por shake",      "sacuda o celular para abrir nota rápida", captureShake, onToggleCaptureShake)
}

@Composable
fun WriteModeSection(
    focusModeEnabled: Boolean,
    onToggleFocusMode: () -> Unit
) {
    SettingsSectionLabel("modo escrita")
    SettingsToggleItem(
        title    = "modo foco",
        subtitle = "esconde a bottom bar e atalhos ao entrar no editor",
        checked  = focusModeEnabled,
        onToggle = onToggleFocusMode
    )
    SettingsDivider()
    Text(
        "quando ativado, o editor abre em tela limpa. desative para voltar ao layout padrão.",
        color      = TextTertiary,
        fontSize   = 11.sp,
        fontFamily = DmSans,
        lineHeight = 16.sp,
        modifier   = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

private data class LangOption(val key: String, val flag: String, val name: String)

private val langOptions = listOf(
    LangOption("pt", "🇧🇷", "português"),
    LangOption("en", "🇺🇸", "english"),
    LangOption("es", "🇪🇸", "español"),
    LangOption("fr", "🇫🇷", "français"),
    LangOption("de", "🇩🇪", "deutsch")
)

@Composable
fun LanguageSection(
    currentLanguage: String,
    onSelectLanguage: (String) -> Unit
) {
    SettingsSectionLabel("idioma")
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        langOptions.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { lang ->
                    val selected = currentLanguage == lang.key
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(SelectorShape)
                            .clickable { onSelectLanguage(lang.key) },
                        color = if (selected) Accent else SurfaceElevated,
                        shape = SelectorShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = lang.flag, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                            Text(
                                text       = lang.name,
                                color      = if (selected) AccentContent else TextSecondary,
                                fontSize   = 13.sp,
                                fontFamily = DmSans
                            )
                        }
                    }
                }
                if (row.size < 2) Spacer(Modifier.weight(1f))
            }
        }
    }
}
