package cl.machukeitor.datoschillan

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import cl.machukeitor.datoschillan.worker.SismoWorker
import java.util.concurrent.TimeUnit

/**
 * Gestiona notificaciones y actualizaciones periódicas de sismos
 */
object SismoNotificationManager {

    private const val SISMO_WORK_NAME = "sismo_updates"
    private const val CHANNEL_ID = "sismos_channel"
    private const val CHANNEL_NAME = "Notificaciones de Sismos"

    /**
     * Inicializar: crear canal de notificación y programar worker
     */
    fun inicializar(context: Context) {
        // 1. Crear canal de notificación (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de sismos detectados cerca de Chillán"
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = context.getSystemService(
                NotificationManager::class.java
            )
            notificationManager?.createNotificationChannel(channel)
        }

        // 2. Programar worker periódico (cada 15 minutos)
        programarActualizacionesPeriodicas(context)
    }

    /**
     * Programa actualizaciones periódicas cada 15 minutos, el mínimo que permite
     * WorkManager (un valor menor se ajusta a 15 sin avisar).
     */
    private fun programarActualizacionesPeriodicas(context: Context) {
        val sismoWork = PeriodicWorkRequestBuilder<SismoWorker>(
            15,
            TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            SISMO_WORK_NAME,
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            sismoWork
        )
    }

    /**
     * Detiene las actualizaciones periódicas
     */
    fun detenerActualizaciones(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(SISMO_WORK_NAME)
    }

    /**
     * Fuerza una actualización inmediata
     */
    fun actualizarAhora(context: Context) {
        val sismoWork = androidx.work.OneTimeWorkRequestBuilder<SismoWorker>()
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "sismo_update_now",
            androidx.work.ExistingWorkPolicy.REPLACE,
            sismoWork
        )
    }
}
