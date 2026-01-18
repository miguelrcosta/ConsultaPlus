package pt.ipp.estg.cmu_grupo7.data.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import pt.ipp.estg.cmu_grupo7.data.NotificationsPrefs

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {

        if (!NotificationsPrefs.isEnabled(applicationContext)) {
            return Result.success()
        }

        val title = inputData.getString("title") ?: "Consulta"
        val message = inputData.getString("message") ?: "Lembrete de consulta"
        val consultaId = inputData.getString("consultaId")

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "consultas_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "Lembretes de Consultas",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val notificationId = consultaId?.hashCode() ?: System.currentTimeMillis().toInt()
        nm.notify(notificationId, notification)

        return Result.success()
    }
}
