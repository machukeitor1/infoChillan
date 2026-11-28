package cl.machukeitor.datoschillan.worker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cl.machukeitor.datoschillan.data.SismoGuardado
import cl.machukeitor.datoschillan.data.SismoStore
import cl.machukeitor.datoschillan.di.ServiceLocator
import cl.machukeitor.datoschillan.model.Sismo
import kotlinx.coroutines.flow.first

/**
 * Worker que actualiza sismos periódicamente en background
 * Se ejecuta cada 15 minutos incluso si la app está cerrada
 */
class SismoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repository = ServiceLocator.sismoRepository
            val store = SismoStore(applicationContext)

            // Obtener sismos del API y filtrar por distancia < 100 km
            val sismosCercanos = repository.filtrarCercanos(repository.obtenerSismos(), 100)

            val sismosActuales = sismosCercanos.map { SismoGuardado(it.fecha, it.magnitudDouble()) }
            val sismosPrevios = store.sismosGuardados.first()

            // Detectar sismos nuevos y comparar magnitud máxima
            val haySismosNuevos = sismosActuales.any { actual ->
                sismosPrevios.none { previo ->
                    previo.fecha == actual.fecha && previo.magnitud == actual.magnitud
                }
            }
            val maxMagActual = sismosCercanos.maxOfOrNull { it.magnitudDouble() } ?: 0.0
            val maxMagPrevia = sismosPrevios.maxOfOrNull { it.magnitud } ?: 0.0

            // Guardar estado actual
            store.guardar(sismosActuales)

            // Notificar solo si hay sismos nuevos o de mayor magnitud
            if (sismosCercanos.isNotEmpty() && (haySismosNuevos || maxMagActual > maxMagPrevia)) {
                enviarNotificacion(applicationContext, sismosCercanos, maxMagActual)
            }

            Result.success()
        } catch (e: Exception) {
            // Si falla, reintentar después (máximo 3 intentos)
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    /**
     * Envía notificación con sismos cercanos
     */
    private fun enviarNotificacion(
        context: Context,
        sismos: List<Sismo>,
        maxMag: Double
    ) {
        try {
            val notificationManager = NotificationManagerCompat.from(context)

            val notificacion = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("⚠️ Sismos cerca de Chillán")
                .setContentText("${sismos.size} sismos a <100km • Magnitud máx: $maxMag")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            // POST_NOTIFICATIONS solo existe desde Android 13; antes no requiere permiso.
            val puedeNotificar = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            if (puedeNotificar) {
                notificationManager.notify(NOTIFICATION_ID, notificacion)
            }
        } catch (e: Exception) {
            // Silenciar errores de notificación
        }
    }

    companion object {
        const val CHANNEL_ID = "sismos_channel"
        const val NOTIFICATION_ID = 1
    }
}
