package com.example.braindump.core

/**
 * Constantes globais do app — nomes de DB, SharedPreferences e jobs do
 * WorkManager. Centralizadas aqui para evitar literais espalhados.
 */
object AppConstants {
    const val DATABASE_NAME       = "braindump_db"
    const val CRYPTO_PREFS_NAME   = "crypto_prefs"
    const val BOOT_PREFS_NAME     = "braindump_boot"

    const val BACKUP_FILE_PREFIX  = "braindump_backup_"

    object Work {
        const val DAILY_BACKUP    = "braindump_daily_backup"
        const val DRIVE_BACKUP    = "braindump_drive_backup"
    }
}
