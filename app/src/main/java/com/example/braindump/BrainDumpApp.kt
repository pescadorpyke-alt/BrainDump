package com.example.braindump

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.braindump.billing.BillingManager
import com.example.braindump.data.worker.BackupScheduler
import com.example.braindump.reminder.NotificationHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@EntryPoint
@InstallIn(SingletonComponent::class)
interface BillingEntryPoint {
    fun billingManager(): BillingManager
}

@HiltAndroidApp
class BrainDumpApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory:   HiltWorkerFactory
    @Inject lateinit var backupScheduler: BackupScheduler

    // Escopo para inicializações não-críticas que podem rodar fora da thread main
    // e fora do ciclo de uma Activity — vivem enquanto o processo viver.
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()

        // Síncrono e leve: precisa estar pronto pra notificações chegarem.
        NotificationHelper.createNotificationChannel(this)

        // Inits não-críticos para o cold start — saem do thread main.
        appScope.launch {
            backupScheduler.schedule()
        }
        appScope.launch {
            EntryPointAccessors
                .fromApplication(this@BrainDumpApp, BillingEntryPoint::class.java)
                .billingManager()
                .init()
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
