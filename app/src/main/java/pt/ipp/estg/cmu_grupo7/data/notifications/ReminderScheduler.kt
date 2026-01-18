package pt.ipp.estg.cmu_grupo7.data.notifications

import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ReminderScheduler {

    private const val TAG_ALL_REMINDERS = "consultas-reminders"

    fun schedule(
        workManager: WorkManager,
        consultaId: String,
        data: String,
        hora: String,
        minutosAntes: Long
    ) {
        val dt = LocalDateTime.parse(
            "$data $hora",
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        )
        val delay = Duration.between(LocalDateTime.now(), dt.minusMinutes(minutosAntes))
        if (delay.isNegative) return

        val input = Data.Builder()
            .putString("title", "Consulta em $hora")
            .putString("message", "Tem consulta às $hora em $data.")
            .putString("consultaId", consultaId)
            .build()

        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay)
            .setInputData(input)
            .addTag(TAG_ALL_REMINDERS)
            .addTag("consulta-$consultaId")
            .build()

        workManager.enqueue(req)
    }

    fun cancel(workManager: WorkManager, consultaId: String) {
        workManager.cancelAllWorkByTag("consulta-$consultaId")
    }

    fun cancelAll(workManager: WorkManager) {
        workManager.cancelAllWorkByTag(TAG_ALL_REMINDERS)
    }
}
