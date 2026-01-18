package pt.ipp.estg.cmu_grupo7.data

import android.content.Context

object SensorsPrefs {
    private const val PREF_NAME = "app_settings"
    private const val KEY_SENSORS = "sensors_enabled"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SENSORS, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SENSORS, enabled)
            .apply()
    }
}
